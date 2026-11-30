import fs from 'fs';
import path from 'path';
import {
  DailyWallpaper,
  DEFAULT_HISTORY,
  DEFAULT_PEVS,
  DEFAULT_QUOTES,
  DEFAULT_REWARDS,
  DEFAULT_USERS,
  DEFAULT_WALLPAPERS,
  MotivationalQuote,
  PEVLocation,
  PartnerReward,
  UserProfile,
  WasteIdentificationResult,
  computeLevelForPoints,
  AccountProfileType,
  ColorBlindnessType,
} from './domain.ts';

export interface EcoAcessDatabase {
  users: UserProfile[];
  pevs: PEVLocation[];
  history: WasteIdentificationResult[];
  rewards: PartnerReward[];
  wallpapers: DailyWallpaper[];
  quotes: MotivationalQuote[];
  updatedAt: string;
}

const DATA_DIR = path.resolve(process.cwd(), 'data');
const DB_PATH = path.join(DATA_DIR, 'ecoacess-db.json');

function createInitialDb(): EcoAcessDatabase {
  return {
    users: JSON.parse(JSON.stringify(DEFAULT_USERS)),
    pevs: JSON.parse(JSON.stringify(DEFAULT_PEVS)),
    history: JSON.parse(JSON.stringify(DEFAULT_HISTORY)),
    rewards: JSON.parse(JSON.stringify(DEFAULT_REWARDS)),
    wallpapers: JSON.parse(JSON.stringify(DEFAULT_WALLPAPERS)),
    quotes: JSON.parse(JSON.stringify(DEFAULT_QUOTES)),
    updatedAt: new Date().toISOString(),
  };
}

let cachedDb: EcoAcessDatabase | null = null;

export function getDb(): EcoAcessDatabase {
  if (cachedDb) return cachedDb;

  try {
    if (!fs.existsSync(DATA_DIR)) {
      fs.mkdirSync(DATA_DIR, { recursive: true });
    }
    if (fs.existsSync(DB_PATH)) {
      const raw = fs.readFileSync(DB_PATH, 'utf-8');
      const parsed = JSON.parse(raw) as Partial<EcoAcessDatabase>;
      const initial = createInitialDb();
      cachedDb = {
        users: Array.isArray(parsed.users) && parsed.users.length > 0 ? parsed.users : initial.users,
        pevs: Array.isArray(parsed.pevs) && parsed.pevs.length > 0 ? parsed.pevs : initial.pevs,
        history: Array.isArray(parsed.history) ? parsed.history : initial.history,
        rewards: Array.isArray(parsed.rewards) && parsed.rewards.length > 0 ? parsed.rewards : initial.rewards,
        wallpapers: Array.isArray(parsed.wallpapers) && parsed.wallpapers.length > 0 ? parsed.wallpapers : initial.wallpapers,
        quotes: Array.isArray(parsed.quotes) && parsed.quotes.length > 0 ? parsed.quotes : initial.quotes,
        updatedAt: parsed.updatedAt || new Date().toISOString(),
      };
      return cachedDb;
    }
  } catch (err) {
    console.warn('[EcoAcess Store] Fallback to initial DB:', err);
  }

  cachedDb = createInitialDb();
  persistDb(cachedDb);
  return cachedDb;
}

export function persistDb(db: EcoAcessDatabase): void {
  db.updatedAt = new Date().toISOString();
  cachedDb = db;
  try {
    if (!fs.existsSync(DATA_DIR)) {
      fs.mkdirSync(DATA_DIR, { recursive: true });
    }
    const tmpPath = `${DB_PATH}.tmp`;
    fs.writeFileSync(tmpPath, JSON.stringify(db, null, 2), 'utf-8');
    fs.renameSync(tmpPath, DB_PATH);
  } catch (err) {
    console.error('[EcoAcess Store] Failed to persist DB:', err);
  }
}

export function loginOrFindUser(usernameOrEmail: string): { user?: UserProfile; blocked?: boolean } {
  const db = getDb();
  const normalized = usernameOrEmail.trim().toLowerCase();

  if (normalized === 'admin') {
    const adminUser = db.users.find(u => u.username.toLowerCase() === 'admin') || DEFAULT_USERS[0];
    return { user: adminUser };
  }

  const found = db.users.find(
    u => u.username.toLowerCase() === normalized || u.email.toLowerCase() === normalized
  );

  if (found) {
    if (found.isBlocked) {
      return { blocked: true };
    }
    return { user: found };
  }

  // Guest / quick session creation (mirrors Web AppContext behavior)
  const cleanUsername = normalized.replace(/\s+/g, '.');
  const newUser: UserProfile = {
    id: 'usr-' + Date.now(),
    name: usernameOrEmail.trim(),
    username: cleanUsername,
    email: `${cleanUsername}@ecoacess.am`,
    colorBlindnessType: 'deuteranopia',
    ecoPoints: 100,
    level: 'Cidadão Consciente',
    role: 'user',
    accountType: 'individual',
    createdAt: new Date().toISOString().split('T')[0],
    isBlocked: false,
  };
  db.users.push(newUser);
  persistDb(db);
  return { user: newUser };
}

export function registerNewUser(payload: {
  name: string;
  email: string;
  username: string;
  colorBlindnessType: ColorBlindnessType;
  accountType?: AccountProfileType;
  guardianName?: string;
  guardianEmail?: string;
}): { user?: UserProfile; error?: string } {
  const db = getDb();
  const accountType: AccountProfileType = payload.accountType === 'family' ? 'family' : 'individual';

  if (!payload.name?.trim() || !payload.email?.trim() || !payload.username?.trim()) {
    return { error: 'Nome, e-mail e nome de usuário são obrigatórios.' };
  }
  if (accountType === 'family' && (!payload.guardianName?.trim() || !payload.guardianEmail?.trim())) {
    return { error: 'Para contas familiares/infantis, os dados do responsável são obrigatórios.' };
  }

  const cleanUsername = payload.username.trim().toLowerCase().replace(/\s+/g, '.');
  const existing = db.users.find(u => u.username.toLowerCase() === cleanUsername);
  if (existing) {
    return { error: 'Este nome de usuário já está em uso.' };
  }

  const newUser: UserProfile = {
    id: 'usr-' + Date.now(),
    name: payload.name.trim(),
    email: payload.email.trim(),
    username: cleanUsername,
    colorBlindnessType: payload.colorBlindnessType || 'none',
    ecoPoints: 150, // Welcome bonus shared rule
    level: accountType === 'family' ? 'Guardião Júnior' : 'Cidadão Consciente',
    role: 'user',
    accountType,
    guardianName: accountType === 'family' ? payload.guardianName?.trim() : undefined,
    guardianEmail: accountType === 'family' ? payload.guardianEmail?.trim() : undefined,
    createdAt: new Date().toISOString().split('T')[0],
    isBlocked: false,
  };

  db.users.push(newUser);
  persistDb(db);
  return { user: newUser };
}

export function recordHistoryItem(
  item: WasteIdentificationResult,
  userId?: string
): { item: WasteIdentificationResult; user?: UserProfile } {
  const db = getDb();
  const entry: WasteIdentificationResult = {
    ...item,
    id: item.id || 'res-' + Date.now(),
    timestamp: item.timestamp || new Date().toISOString(),
    userId,
  };

  // Avoid duplicate IDs if client retries
  if (!db.history.some(h => h.id === entry.id)) {
    db.history.unshift(entry);
    // Keep most recent 100 items to keep DB lightweight
    if (db.history.length > 100) {
      db.history = db.history.slice(0, 100);
    }
  }

  let updatedUser: UserProfile | undefined;
  if (userId) {
    db.users = db.users.map(u => {
      if (u.id === userId) {
        const newPoints = u.ecoPoints + (entry.ecoPoints || 0);
        const newLevel = computeLevelForPoints(newPoints, u.level, u.accountType);
        updatedUser = { ...u, ecoPoints: newPoints, level: newLevel };
        return updatedUser;
      }
      return u;
    });
  }

  persistDb(db);
  return { item: entry, user: updatedUser };
}

export function redeemUserReward(
  userId: string,
  rewardId: string
): { success: boolean; user?: UserProfile; reward?: PartnerReward; error?: string } {
  const db = getDb();
  const user = db.users.find(u => u.id === userId);
  const reward = db.rewards.find(r => r.id === rewardId);

  if (!user) return { success: false, error: 'Usuário não encontrado.' };
  if (!reward) return { success: false, error: 'Recompensa não encontrada.' };
  if (user.ecoPoints < reward.pointsCost) {
    return { success: false, error: 'EcoPontos insuficientes para este resgate.' };
  }

  const updatedUser: UserProfile = {
    ...user,
    ecoPoints: user.ecoPoints - reward.pointsCost,
  };
  db.users = db.users.map(u => (u.id === userId ? updatedUser : u));
  persistDb(db);

  return { success: true, user: updatedUser, reward };
}
