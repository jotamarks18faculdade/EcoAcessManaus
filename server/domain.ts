export type ColorBlindnessType =
  | 'none'
  | 'protanopia'
  | 'deuteranopia'
  | 'tritanopia'
  | 'achromatopsia'
  | 'unknown';

export type WasteCategory =
  | 'plastic'
  | 'paper'
  | 'glass'
  | 'metal'
  | 'organic'
  | 'electronic'
  | 'hazardous';

export type AccountProfileType = 'individual' | 'family';

export interface WasteCategoryInfo {
  id: WasteCategory;
  name: string;
  colorName: string;
  baseColor: string;
  colorAddSymbol: string;
  patternId: string;
  patternDescription: string;
  iconName: string;
  standardDisposalNotice: string;
  decompositionTime: string;
}

export interface WasteIdentificationResult {
  id: string;
  name: string;
  category: WasteCategory;
  confidence: number;
  imageUrl: string;
  timestamp: string;
  instructions: string[];
  cleanlinessNotice: string;
  decompositionTime: string;
  environmentalImpact: string;
  ecoPoints: number;
  recommendedPevId: string;
  userId?: string;
}

export interface PEVLocation {
  id: string;
  name: string;
  neighborhood: string;
  address: string;
  reference: string;
  coordinates: {
    lat: number;
    lng: number;
    x: number;
    y: number;
  };
  acceptedCategories: WasteCategory[];
  openingHours: string;
  managedBy: string;
  contactPhone?: string;
}

export interface MotivationalQuote {
  id: string;
  text: string;
  authorOrContext: string;
  theme: 'inclusao' | 'sustentabilidade' | 'autonomia' | 'manaus';
  active: boolean;
}

export interface DailyWallpaper {
  id: string;
  title: string;
  description: string;
  imageUrl: string;
  themeTag: string;
  photographerOrSource: string;
  active: boolean;
}

export interface UserProfile {
  id: string;
  name: string;
  username: string;
  email: string;
  colorBlindnessType: ColorBlindnessType;
  ecoPoints: number;
  level: string;
  role: 'user' | 'admin';
  createdAt: string;
  isBlocked?: boolean;
  accountType?: AccountProfileType;
  guardianName?: string;
  guardianEmail?: string;
}

export interface PartnerReward {
  id: string;
  partnerName: string;
  title: string;
  description: string;
  pointsCost: number;
  category: string;
  discountCode: string;
  icon: string;
}

export interface GraphNode {
  id: string;
  name: string;
  x: number;
  y: number;
  neighborhood: string;
}

export interface GraphEdge {
  from: string;
  to: string;
  distanceKm: number;
  streetName: string;
}

export interface RoutePath {
  nodes: GraphNode[];
  totalDistanceKm: number;
  estimatedMinutes: number;
  instructions: {
    step: number;
    instruction: string;
    street: string;
    distanceKm: number;
    icon: string;
  }[];
}

export const WASTE_CATEGORIES_INFO: Record<WasteCategory, WasteCategoryInfo> = {
  plastic: {
    id: 'plastic',
    name: 'Plástico',
    colorName: 'Vermelho (Norma CONAMA)',
    baseColor: '#DC2626',
    colorAddSymbol: 'ColorADD: Traço Diagonal (Slash /)',
    patternId: 'pattern-plastic',
    patternDescription: 'Listras Diagonais a 45 Graus',
    iconName: 'Package',
    standardDisposalNotice: 'Lave o recipiente para retirar resíduos orgânicos, amasse para reduzir o volume e descarte com a tampa acoplada.',
    decompositionTime: '400 a 450 anos',
  },
  paper: {
    id: 'paper',
    name: 'Papel e Papelão',
    colorName: 'Azul (Norma CONAMA)',
    baseColor: '#2563EB',
    colorAddSymbol: 'ColorADD: Triângulo para Baixo (▼)',
    patternId: 'pattern-paper',
    patternDescription: 'Listras Horizontais Paralelas',
    iconName: 'FileText',
    standardDisposalNotice: 'Mantenha seco e limpo. Dobre as caixas de papelão. Não misture com papel engordurado ou térmico de cupom fiscal.',
    decompositionTime: '3 a 6 meses',
  },
  glass: {
    id: 'glass',
    name: 'Vidro',
    colorName: 'Verde (Norma CONAMA)',
    baseColor: '#059669',
    colorAddSymbol: 'ColorADD: Triângulos Opostos / Ampulheta (▲▼)',
    patternId: 'pattern-glass',
    patternDescription: 'Grade de Losangos Diamantados',
    iconName: 'Wine',
    standardDisposalNotice: 'Lave garrafas e potes. Se estiver quebrado, envolva em jornal ou coloque dentro de uma caixa para segurança dos catadores.',
    decompositionTime: 'Indeterminado (mais de 4.000 anos)',
  },
  metal: {
    id: 'metal',
    name: 'Metal e Alumínio',
    colorName: 'Amarelo (Norma CONAMA)',
    baseColor: '#D97706',
    colorAddSymbol: 'ColorADD: Triângulo para Cima (▲)',
    patternId: 'pattern-metal',
    patternDescription: 'Pontilhado Denso de Círculos',
    iconName: 'Zap',
    standardDisposalNotice: 'Enxágue latas de conserva ou bebidas. Amasse as latas de alumínio para facilitar transporte e triagem.',
    decompositionTime: '100 a 500 anos (Alumínio)',
  },
  organic: {
    id: 'organic',
    name: 'Resíduo Orgânico',
    colorName: 'Marrom (Norma CONAMA)',
    baseColor: '#92400E',
    colorAddSymbol: 'ColorADD: Composto Marrom (/ ▲ ▼)',
    patternId: 'pattern-organic',
    patternDescription: 'Linhas Onduladas Sinusoidais',
    iconName: 'Apple',
    standardDisposalNotice: 'Cascas de frutas, sobras vegetais e borra de café devem ser destinados à compostagem doméstica ou comunitária.',
    decompositionTime: '2 a 12 meses',
  },
  electronic: {
    id: 'electronic',
    name: 'Eletroeletrônico (E-Waste)',
    colorName: 'Verde Petróleo / Cinza Tecnológico',
    baseColor: '#0D9488',
    colorAddSymbol: 'Símbolo Circuito Integrado com Pinos',
    patternId: 'pattern-electronic',
    patternDescription: 'Malha de Microchip e Trilhas',
    iconName: 'Cpu',
    standardDisposalNotice: 'Nunca jogue no lixo comum. Metais pesados contaminam o lençol freático e igarapés. Entregue no PEV especializado de Manaus.',
    decompositionTime: 'Indeterminado (tóxico)',
  },
  hazardous: {
    id: 'hazardous',
    name: 'Pilhas, Baterias e Perigoso',
    colorName: 'Laranja / Alerta',
    baseColor: '#7C3AED',
    colorAddSymbol: 'Alerta Triângular com Exclamação (⚠)',
    patternId: 'pattern-hazardous',
    patternDescription: 'Hachura Cruzada Diagonal Dupla',
    iconName: 'AlertTriangle',
    standardDisposalNotice: 'Isolar os polos com fita adesiva para evitar curto-circuito e entregar exclusivamente nos pontos de logística reversa.',
    decompositionTime: 'Indeterminado (altamente contaminante)',
  },
};

export const MANAUS_GRAPH_NODES: Record<string, GraphNode> = {
  centro: { id: 'centro', name: 'Centro Histórico (Teatro / Adolpho Lisboa)', x: 420, y: 780, neighborhood: 'Centro' },
  praca14: { id: 'praca14', name: 'Praça 14 / Cachoeirinha', x: 490, y: 740, neighborhood: 'Praça 14 de Janeiro' },
  bilhares: { id: 'bilhares', name: 'Parque dos Bilhares (São Geraldo)', x: 410, y: 620, neighborhood: 'São Geraldo' },
  adrianopolis: { id: 'adrianopolis', name: 'Adrianópolis / Mário Ypiranga', x: 500, y: 610, neighborhood: 'Adrianópolis' },
  parque10: { id: 'parque10', name: 'Parque 10 de Novembro (CSU)', x: 520, y: 530, neighborhood: 'Parque 10' },
  flores: { id: 'flores', name: 'Flores / Torquato Tapajós', x: 440, y: 490, neighborhood: 'Flores' },
  redencao: { id: 'redencao', name: 'Redenção / Alvorada (Des. João Machado)', x: 330, y: 550, neighborhood: 'Redenção' },
  pontanegra: { id: 'pontanegra', name: 'Ponta Negra (Av. Coronel Teixeira)', x: 190, y: 510, neighborhood: 'Ponta Negra' },
  taruma: { id: 'taruma', name: 'Tarumã (Av. do Turismo)', x: 210, y: 350, neighborhood: 'Tarumã' },
  cidadenova: { id: 'cidadenova', name: 'Cidade Nova (Parque Estadual Sumaúma)', x: 510, y: 340, neighborhood: 'Cidade Nova' },
  aleixo: { id: 'aleixo', name: 'Aleixo / Ephigênio Salles (V8)', x: 590, y: 590, neighborhood: 'Aleixo' },
  coroado: { id: 'coroado', name: 'Coroado / UFAM (Av. Rodrigo Otávio)', x: 670, y: 650, neighborhood: 'Coroado' },
  jorgeteixeira: { id: 'jorgeteixeira', name: 'Jorge Teixeira / Grande Vitória', x: 780, y: 430, neighborhood: 'Jorge Teixeira' },
};

export const MANAUS_GRAPH_EDGES: GraphEdge[] = [
  { from: 'centro', to: 'praca14', distanceKm: 2.1, streetName: 'Av. Sete de Setembro / Castelo Branco' },
  { from: 'centro', to: 'bilhares', distanceKm: 3.4, streetName: 'Av. Constantino Nery' },
  { from: 'praca14', to: 'adrianopolis', distanceKm: 2.8, streetName: 'Av. Maceió' },
  { from: 'bilhares', to: 'adrianopolis', distanceKm: 1.9, streetName: 'Rua Djalma Batista / Maromba' },
  { from: 'bilhares', to: 'redencao', distanceKm: 3.6, streetName: 'Av. Desembargador João Machado' },
  { from: 'bilhares', to: 'flores', distanceKm: 3.2, streetName: 'Av. Djalma Batista' },
  { from: 'adrianopolis', to: 'parque10', distanceKm: 2.3, streetName: 'Av. Mário Ypiranga Monteiro' },
  { from: 'adrianopolis', to: 'aleixo', distanceKm: 2.5, streetName: 'Av. Ephigênio Salles (V8)' },
  { from: 'redencao', to: 'pontanegra', distanceKm: 4.8, streetName: 'Av. Coronel Teixeira' },
  { from: 'redencao', to: 'flores', distanceKm: 2.7, streetName: 'Av. Prof. Nilton Lins' },
  { from: 'pontanegra', to: 'taruma', distanceKm: 5.9, streetName: 'Av. do Turismo' },
  { from: 'taruma', to: 'cidadenova', distanceKm: 7.2, streetName: 'Av. Santos Dumont / Torquato' },
  { from: 'flores', to: 'cidadenova', distanceKm: 4.5, streetName: 'Av. Torquato Tapajós / Max Teixeira' },
  { from: 'parque10', to: 'cidadenova', distanceKm: 5.1, streetName: 'Av. Timbiras' },
  { from: 'parque10', to: 'aleixo', distanceKm: 2.4, streetName: 'Av. Paraíba / Morada do Sol' },
  { from: 'aleixo', to: 'coroado', distanceKm: 3.1, streetName: 'Av. André Araújo' },
  { from: 'praca14', to: 'coroado', distanceKm: 4.2, streetName: 'Av. Rodrigo Otávio' },
  { from: 'cidadenova', to: 'jorgeteixeira', distanceKm: 6.8, streetName: 'Av. Camapuã / Noel Nutels' },
  { from: 'coroado', to: 'jorgeteixeira', distanceKm: 7.5, streetName: 'Av. Cosme Ferreira / Autaz Mirim' },
];

export function computeLevelForPoints(points: number, currentLevel?: string, accountType?: AccountProfileType): string {
  if (currentLevel === 'Administrador do Sistema') return currentLevel;
  if (points >= 1000) return 'Embaixador da Amazônia';
  if (points >= 500) return 'Guardião dos Igarapés';
  if (points >= 250) return 'Protetor da Floresta';
  return accountType === 'family' ? 'Guardião Júnior' : 'Cidadão Consciente';
}

function heuristicDistance(nodeA: GraphNode, nodeB: GraphNode): number {
  const dx = nodeA.x - nodeB.x;
  const dy = nodeA.y - nodeB.y;
  return (Math.sqrt(dx * dx + dy * dy) / 100) * 1.5;
}

export function calculateShortestPath(
  startNodeId: string,
  targetNodeId: string,
  algorithm: 'dijkstra' | 'astar' = 'astar'
): RoutePath | null {
  const nodes = MANAUS_GRAPH_NODES;
  if (!nodes[startNodeId] || !nodes[targetNodeId]) return null;

  const adj: Record<string, { to: string; distanceKm: number; streetName: string }[]> = {};
  Object.keys(nodes).forEach(id => { adj[id] = []; });
  MANAUS_GRAPH_EDGES.forEach(edge => {
    adj[edge.from]?.push({ to: edge.to, distanceKm: edge.distanceKm, streetName: edge.streetName });
    adj[edge.to]?.push({ to: edge.from, distanceKm: edge.distanceKm, streetName: edge.streetName });
  });

  if (startNodeId === targetNodeId) {
    const node = nodes[startNodeId];
    return {
      nodes: [node],
      totalDistanceKm: 0.1,
      estimatedMinutes: 2,
      instructions: [
        {
          step: 1,
          instruction: `Você já está nas imediações de ${node.name}. Descarte seguro a poucos passos.`,
          street: node.neighborhood,
          distanceKm: 0.1,
          icon: 'check',
        },
      ],
    };
  }

  const gScore: Record<string, number> = {};
  const fScore: Record<string, number> = {};
  const previousNode: Record<string, string | null> = {};
  const streetUsed: Record<string, string> = {};
  const openSet = new Set<string>([startNodeId]);
  const closedSet = new Set<string>();

  Object.keys(nodes).forEach(id => {
    gScore[id] = Infinity;
    fScore[id] = Infinity;
    previousNode[id] = null;
  });

  gScore[startNodeId] = 0;
  fScore[startNodeId] = algorithm === 'astar' ? heuristicDistance(nodes[startNodeId], nodes[targetNodeId]) : 0;

  while (openSet.size > 0) {
    let current: string | null = null;
    let lowestF = Infinity;
    openSet.forEach(nodeId => {
      if (fScore[nodeId] < lowestF) {
        lowestF = fScore[nodeId];
        current = nodeId;
      }
    });

    if (!current || current === targetNodeId) break;

    openSet.delete(current);
    closedSet.add(current);

    for (const neighbor of adj[current] || []) {
      if (closedSet.has(neighbor.to)) continue;
      const tentativeG = gScore[current] + neighbor.distanceKm;
      if (tentativeG < gScore[neighbor.to]) {
        previousNode[neighbor.to] = current;
        streetUsed[neighbor.to] = neighbor.streetName;
        gScore[neighbor.to] = tentativeG;
        const h = algorithm === 'astar' ? heuristicDistance(nodes[neighbor.to], nodes[targetNodeId]) : 0;
        fScore[neighbor.to] = tentativeG + h;
        openSet.add(neighbor.to);
      }
    }
  }

  if (gScore[targetNodeId] === Infinity) return null;

  const pathNodes: GraphNode[] = [];
  let curr: string | null = targetNodeId;
  while (curr) {
    pathNodes.unshift(nodes[curr]);
    curr = previousNode[curr];
  }

  const totalDistance = Math.round(gScore[targetNodeId] * 10) / 10;
  const estimatedMinutes = Math.max(5, Math.round((totalDistance / 22) * 60) + 2);

  const instructions = [];
  for (let i = 0; i < pathNodes.length - 1; i++) {
    const from = pathNodes[i];
    const to = pathNodes[i + 1];
    const street = streetUsed[to.id] || 'Via de Acesso Local';
    const edge = adj[from.id]?.find(e => e.to === to.id);
    const dist = edge ? edge.distanceKm : 1.2;

    instructions.push({
      step: i + 1,
      instruction: i === 0
        ? `Partida de ${from.name}: siga pela ${street} em direção a ${to.neighborhood}.`
        : `Continue pela ${street} até atingir ${to.name}.`,
      street,
      distanceKm: dist,
      icon: i === 0 ? 'navigation' : (i % 2 === 0 ? 'arrow-right' : 'arrow-up'),
    });
  }

  instructions.push({
    step: instructions.length + 1,
    instruction: `Chegada ao Ponto de Entrega Voluntária: ${nodes[targetNodeId].name}. Estacionamento e baias acessíveis disponíveis.`,
    street: nodes[targetNodeId].neighborhood,
    distanceKm: 0.1,
    icon: 'check-circle',
  });

  return {
    nodes: pathNodes,
    totalDistanceKm: totalDistance,
    estimatedMinutes,
    instructions,
  };
}

export const DEFAULT_PEVS: PEVLocation[] = [
  {
    id: 'pev-sumauma',
    name: 'PEV Parque Estadual Sumaúma',
    neighborhood: 'Cidade Nova',
    address: 'Av. Noel Nutels, s/n - Cidade Nova, Manaus - AM',
    reference: 'Próximo ao Sumaúma Park Shopping e Unidade de Conservação',
    coordinates: { lat: -3.0384, lng: -59.9928, x: 510, y: 340 },
    acceptedCategories: ['plastic', 'paper', 'glass', 'metal', 'electronic'],
    openingHours: 'Segunda a Sábado, das 07:00 às 17:00',
    managedBy: 'SEMULSP / SEMA Manaus',
    contactPhone: '(92) 3216-9000',
  },
  {
    id: 'pev-bilhares',
    name: 'PEV Parque dos Bilhares',
    neighborhood: 'São Geraldo / Chapada',
    address: 'Av. Constantino Nery, s/n - São Geraldo, Manaus - AM',
    reference: 'Entrada da 2ª Etapa, ao lado da ciclovia e passarela',
    coordinates: { lat: -3.1075, lng: -60.0245, x: 410, y: 620 },
    acceptedCategories: ['plastic', 'paper', 'glass', 'metal'],
    openingHours: 'Todos os dias, das 06:00 às 20:00',
    managedBy: 'SEMULSP Coleta Seletiva',
    contactPhone: '(92) 3216-9012',
  },
  {
    id: 'ecoponto-redencao',
    name: 'Ecoponto Municipal Redenção',
    neighborhood: 'Redenção / Alvorada',
    address: 'Rua Gurupi c/ Av. Des. João Machado - Redenção, Manaus - AM',
    reference: 'Ao lado do Centro de Convivência da Família',
    coordinates: { lat: -3.0782, lng: -60.0521, x: 330, y: 550 },
    acceptedCategories: ['plastic', 'paper', 'glass', 'metal', 'electronic', 'hazardous'],
    openingHours: 'Segunda a Sexta das 08:00 às 16:30 | Sábado das 08:00 às 12:00',
    managedBy: 'Prefeitura de Manaus - SEMULSP',
    contactPhone: '(92) 3216-9020',
  },
  {
    id: 'ecoponto-coroado',
    name: 'Ecoponto e Coleta Seletiva Coroado',
    neighborhood: 'Coroado',
    address: 'Av. Rodrigo Otávio, 2500 - Coroado, Manaus - AM',
    reference: 'Em frente ao Campus Universitário UFAM',
    coordinates: { lat: -3.0991, lng: -59.9782, x: 670, y: 650 },
    acceptedCategories: ['plastic', 'paper', 'glass', 'metal', 'electronic'],
    openingHours: 'Segunda a Sábado, das 07:30 às 17:00',
    managedBy: 'Cooperativa EcoRecicla Manaus & SEMULSP',
    contactPhone: '(92) 98412-3344',
  },
  {
    id: 'pev-pontanegra',
    name: 'PEV Orla da Ponta Negra',
    neighborhood: 'Ponta Negra',
    address: 'Av. Coronel Teixeira, s/n - Ponta Negra, Manaus - AM',
    reference: 'Calçadão turístico, próximo ao anfiteatro e quiosques',
    coordinates: { lat: -3.0612, lng: -60.0987, x: 190, y: 510 },
    acceptedCategories: ['plastic', 'glass', 'metal', 'paper'],
    openingHours: '24 horas com acesso ao PEV comunitário',
    managedBy: 'SEMULSP / Programa Orla Sustentável',
    contactPhone: '(92) 3216-9005',
  },
  {
    id: 'pev-adrianopolis',
    name: 'PEV Praça Nossa Senhora de Nazaré',
    neighborhood: 'Adrianópolis',
    address: 'Av. Mário Ypiranga, 1200 - Adrianópolis, Manaus - AM',
    reference: 'Em frente ao Manauara Shopping e praça arborizada',
    coordinates: { lat: -3.1088, lng: -60.0101, x: 500, y: 610 },
    acceptedCategories: ['plastic', 'paper', 'glass', 'metal'],
    openingHours: 'Diariamente das 07:00 às 19:00',
    managedBy: 'SEMULSP Manaus',
    contactPhone: '(92) 3216-9014',
  },
  {
    id: 'central-taruma',
    name: 'Central de Logística Reversa Tarumã',
    neighborhood: 'Tarumã',
    address: 'Av. do Turismo, 4200 - Tarumã, Manaus - AM',
    reference: 'Próximo à entrada da Estrada do Cetur',
    coordinates: { lat: -2.9984, lng: -60.0655, x: 210, y: 350 },
    acceptedCategories: ['electronic', 'hazardous', 'plastic', 'metal'],
    openingHours: 'Segunda a Sexta, das 08:00 às 17:00',
    managedBy: 'Associação Brasileira de Reciclagem Eletroeletrônica (ABREE)',
    contactPhone: '(92) 3658-1122',
  },
  {
    id: 'pev-centro-mercado',
    name: 'PEV Mercado Municipal Adolpho Lisboa',
    neighborhood: 'Centro Histórico',
    address: 'Rua dos Barés, 46 - Centro, Manaus - AM',
    reference: 'Ao lado do porto fluvial e orla do Rio Negro',
    coordinates: { lat: -3.1415, lng: -60.0242, x: 420, y: 780 },
    acceptedCategories: ['plastic', 'metal', 'glass', 'organic'],
    openingHours: 'Segunda a Sábado, das 06:00 às 18:00 | Domingo até 12:00',
    managedBy: 'SEMULSP / Feirantes Sustentáveis de Manaus',
    contactPhone: '(92) 3216-9040',
  },
];

export const DEFAULT_REWARDS: PartnerReward[] = [
  {
    id: 'rew-1',
    partnerName: 'Feira Agroecológica Manaus',
    title: 'Desconto de R$ 15 em Cesta Orgânica Regional',
    description: 'Válido na feira de produtores rurais sustentáveis no Parque dos Bilhares.',
    pointsCost: 200,
    category: 'Alimentação Sustentável',
    discountCode: 'ECO-AGRO-MANAUS-15',
    icon: 'ShoppingBag',
  },
  {
    id: 'rew-2',
    partnerName: 'Livraria Regional Valer Manaus',
    title: '20% OFF em Livros Amazônicos e Educação Ambiental',
    description: 'Válido em qualquer unidade física no Centro Histórico de Manaus.',
    pointsCost: 350,
    category: 'Cultura & Educação',
    discountCode: 'ECO-VALER-AMAZONAS-20',
    icon: 'BookOpen',
  },
  {
    id: 'rew-3',
    partnerName: 'Café Regional Tapiri Tarumã',
    title: 'X-Caboquinho + Suco Natural Grátis',
    description: 'Troque seus EcoPontos por um café regional completo à beira do Tarumã.',
    pointsCost: 500,
    category: 'Gastronomia Regional',
    discountCode: 'ECO-TAPIRI-CABOQUINHO',
    icon: 'Coffee',
  },
  {
    id: 'rew-4',
    partnerName: 'BioAmazonas Cosméticos Sustentáveis',
    title: 'R$ 25 de Desconto em Produtos com Refil Ecológico',
    description: 'Incentivo ao uso de refis biodegradáveis feitos com óleos da Amazônia.',
    pointsCost: 400,
    category: 'Cosméticos & Refil',
    discountCode: 'ECO-BIOAMAZONAS-REFIL',
    icon: 'Sparkles',
  },
];

export const DEFAULT_WALLPAPERS: DailyWallpaper[] = [
  {
    id: 'amz-teatro-manaus',
    title: 'Teatro Amazonas & Praça São Sebastião',
    description: 'O patrimônio histórico da capital do Amazonas cercado por áreas verdes preservadas.',
    imageUrl: 'https://images.unsplash.com/photo-1596484552834-6a58f850e0a1?auto=format&fit=crop&w=1200&q=80',
    themeTag: 'Manaus Histórica & Patrimônio',
    photographerOrSource: 'Patrimônio Cultural do Amazonas',
    active: true,
  },
  {
    id: 'amz-rio-negro-aguas',
    title: 'Águas Negras do Rio Negro em Manaus',
    description: 'O maior rio de águas pretas do mundo, bacia vital que acolhe a cidade de Manaus.',
    imageUrl: 'https://images.unsplash.com/photo-1507525428034-b723cf961d3e?auto=format&fit=crop&w=1200&q=80',
    themeTag: 'Rios de Manaus & Preservação',
    photographerOrSource: 'Guia Ambiental Rio Negro',
    active: true,
  },
  {
    id: 'amz-floresta-canopy',
    title: 'Floresta Amazônica Densa & Biodiversidade',
    description: 'A riqueza da fauna e flora amazônica preservada pelo descarte consciente de resíduos.',
    imageUrl: 'https://images.unsplash.com/photo-1516026672322-bc52d61a55d5?auto=format&fit=crop&w=1200&q=80',
    themeTag: 'Biodiversidade Amazônica',
    photographerOrSource: 'Instituto Chico Mendes de Conservação',
    active: true,
  },
  {
    id: 'amz-coleta-seletiva-manaus',
    title: 'Coleta Seletiva & Economia Circular em Manaus',
    description: 'Materiais recicláveis limpos e organizados nos PEVs municipais de Manaus.',
    imageUrl: 'https://images.unsplash.com/photo-1532996122724-e3c354a0b15b?auto=format&fit=crop&w=1200&q=80',
    themeTag: 'Reciclagem & Sustentabilidade',
    photographerOrSource: 'Cooperativas de Catadores de Manaus',
    active: true,
  },
  {
    id: 'amz-inclusao-tecnologia',
    title: 'Tecnologia Acessível & Design Universal',
    description: 'Inclusão digital permitindo que pessoas com daltonismo participem ativamente da reciclagem.',
    imageUrl: 'https://images.unsplash.com/photo-1573496359142-b8d87734a5a2?auto=format&fit=crop&w=1200&q=80',
    themeTag: 'Inclusão & Acessibilidade',
    photographerOrSource: 'Inclusão Digital Amazonas',
    active: true,
  },
];

export const DEFAULT_QUOTES: MotivationalQuote[] = [
  {
    id: 'quote-1',
    text: 'A acessibilidade transforma informação em autonomia.',
    authorOrContext: 'Princípio do Design Universal',
    theme: 'autonomia',
    active: true,
  },
  {
    id: 'quote-2',
    text: 'Cada escolha correta ajuda a construir uma Manaus mais sustentável.',
    authorOrContext: 'EcoAcess Manaus',
    theme: 'manaus',
    active: true,
  },
  {
    id: 'quote-3',
    text: 'Sua diferença não limita sua capacidade de transformar o mundo.',
    authorOrContext: 'Inclusão & Cidadania',
    theme: 'inclusao',
    active: true,
  },
  {
    id: 'quote-4',
    text: 'Cuidar do meio ambiente também é promover inclusão.',
    authorOrContext: 'Sustentabilidade Social',
    theme: 'sustentabilidade',
    active: true,
  },
  {
    id: 'quote-5',
    text: 'Tecnologia acessível é tecnologia para todos.',
    authorOrContext: 'Acessibilidade Digital',
    theme: 'autonomia',
    active: true,
  },
];

export const DEFAULT_USERS: UserProfile[] = [
  {
    id: 'admin-1',
    name: 'Administrador EcoAcess',
    username: 'admin',
    email: 'admin@semulsp.manaus.gov.br',
    colorBlindnessType: 'none',
    ecoPoints: 1250,
    level: 'Administrador do Sistema',
    role: 'admin',
    accountType: 'individual',
    createdAt: '2026-01-10',
    isBlocked: false,
  },
  {
    id: 'user-1',
    name: 'Thiago Barreto',
    username: 'thiago.am',
    email: 'thiago.manaus@gmail.com',
    colorBlindnessType: 'deuteranopia',
    ecoPoints: 420,
    level: 'Guardião dos Igarapés',
    role: 'user',
    accountType: 'family',
    guardianName: 'Carlos Barreto',
    guardianEmail: 'carlos.barreto@gmail.com',
    createdAt: '2026-03-01',
    isBlocked: false,
  },
  {
    id: 'user-2',
    name: 'Larissa Marinho (Educadora)',
    username: 'larissa.eco',
    email: 'larissa.recicla@outlook.com',
    colorBlindnessType: 'protanopia',
    ecoPoints: 280,
    level: 'Protetor da Floresta',
    role: 'user',
    accountType: 'individual',
    createdAt: '2026-03-15',
    isBlocked: false,
  },
  {
    id: 'user-3',
    name: 'Lucas Tananta (Universitário)',
    username: 'lucas.am',
    email: 'lucas.tananta@ufam.edu.br',
    colorBlindnessType: 'tritanopia',
    ecoPoints: 150,
    level: 'Cidadão Consciente',
    role: 'user',
    accountType: 'individual',
    createdAt: '2026-04-02',
    isBlocked: false,
  },
];

export const DEFAULT_HISTORY: WasteIdentificationResult[] = [
  {
    id: 'hist-1',
    name: 'Garrafa PET Guaraná Baré 2L',
    category: 'plastic',
    confidence: 0.96,
    imageUrl: 'https://images.unsplash.com/photo-1523362628745-0c100150b504?auto=format&fit=crop&w=400&q=80',
    timestamp: new Date(Date.now() - 86400000).toISOString(),
    instructions: ['Enxágue o excesso de líquido', 'Amasse e rosqueie a tampa', 'Descarte no PEV Parque dos Bilhares'],
    cleanlinessNotice: 'Limpo e seco.',
    decompositionTime: '450 anos',
    environmentalImpact: 'Protege o Igarapé do Mindu.',
    ecoPoints: 50,
    recommendedPevId: 'pev-bilhares',
  },
  {
    id: 'hist-2',
    name: 'Lata de Alumínio 350ml',
    category: 'metal',
    confidence: 0.98,
    imageUrl: 'https://images.unsplash.com/photo-1530587191325-3db32d826c18?auto=format&fit=crop&w=400&q=80',
    timestamp: new Date(Date.now() - 172800000).toISOString(),
    instructions: ['Drene todo líquido', 'Amasse a lata', 'Entregue no PEV Parque Sumaúma'],
    cleanlinessNotice: 'Prensada e seca.',
    decompositionTime: '200 anos',
    environmentalImpact: 'Economia de 95% de energia elétrica.',
    ecoPoints: 60,
    recommendedPevId: 'pev-sumauma',
  },
];
