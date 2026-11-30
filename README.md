<p align="center">
  <img src="assets/banner-ecoacess-manaus.png" alt="EcoAcess Manaus — IA para acessibilidade no descarte de resíduos" width="100%">
</p>

<h1 align="center">EcoAcess Manaus</h1>

<p align="center"><strong>Identificação sem barreiras: acessibilidade e sustentabilidade no descarte de resíduos em Manaus.</strong></p>

## Sobre o projeto

O **EcoAcess Manaus** é uma aplicação web que busca tornar a identificação e a separação de resíduos mais acessíveis. A experiência combina classificação de resíduos por imagem, orientações de descarte e recursos visuais que ajudam a não depender exclusivamente das cores — uma consideração importante para pessoas com daltonismo.

O projeto tem como objetivos:

- apoiar a identificação e a separação de resíduos;
- tornar as informações de descarte mais claras e acessíveis;
- incentivar práticas sustentáveis e a destinação responsável de resíduos em Manaus;
- oferecer uma experiência digital utilizável em diferentes tamanhos de tela.

> **Escopo do repositório:** este código implementa uma aplicação web React com servidor Express. Não é uma landing page estática, nem um aplicativo React Native/Expo. Recursos como publicação de dados abertos, cadastro de parceiros, formulário de contato ou rotas urbanas não são descritos aqui como funcionalidades implementadas.

## Funcionalidades

| Recurso | O que oferece |
| --- | --- |
| Identificação por imagem | Envia uma imagem para classificação de resíduo com Gemini; há uma resposta de contingência quando a IA não está disponível. |
| Recomendações de descarte | Apresenta categoria, instruções de preparo, aviso de limpeza, impacto ambiental estimado e pontos ecológicos. |
| Acessibilidade cromática | A interface busca complementar as cores com padrões, texto e elementos visuais descritivos. |
| Telas da aplicação | Inclui entrada/cadastro, início, câmera, mapa, histórico, acessibilidade, recompensas e painel administrativo. |
| Layout responsivo | Permite alternar entre uma moldura de celular e uma apresentação em modo computador. |

As informações sobre pontos de entrega e recomendações devem ser verificadas localmente antes de serem tratadas como orientação oficial, pois disponibilidade, localização e horários podem mudar.

## Tecnologias

| Área | Tecnologias utilizadas |
| --- | --- |
| Interface | React 19, TypeScript e Vite 8 |
| Servidor e API | Node.js e Express 4 |
| Classificação de imagens | Google GenAI SDK (`@google/genai`) |
| Estilo e ícones | Tailwind CSS 4 e Lucide React |

## Requisitos

- Node.js e npm instalados;
- uma chave de API Gemini para habilitar a classificação por IA. Sem a chave, o servidor retorna uma classificação de contingência.

## Executar localmente

1. Clone este repositório e acesse a pasta:

   ```bash
   git clone https://github.com/jotamarks18faculdade/EcoAcessManaus.git
   cd EcoAcessManaus
   ```

2. Instale as dependências:

   ```bash
   npm install
   ```

3. Crie um arquivo `.env` na raiz e informe sua chave Gemini:

   ```env
   GEMINI_API_KEY=sua_chave_gemini
   ```

   Use `.env.example` como referência. Não compartilhe a chave e não faça commit do arquivo `.env`.

4. Inicie o servidor de desenvolvimento:

   ```bash
   npm run dev
   ```

5. Abra o endereço exibido no terminal. A porta padrão é `3000`.

## Scripts disponíveis

| Comando | Descrição |
| --- | --- |
| `npm run dev` | Inicia o servidor Express e a interface Vite em modo de desenvolvimento. |
| `npm run build` | Compila a interface para produção na pasta `dist`. |
| `npm start` | Inicia o servidor da aplicação. Para produção, compile primeiro e defina `NODE_ENV=production`. |
| `npm run preview` | Inicia o preview de produção do Vite. |
| `npm run lint` | Verifica os tipos TypeScript (`tsc --noEmit`). |

## API

- `GET /api/health` — retorna o estado do servidor e informa se a chave Gemini está configurada, sem revelar seu valor.
- `POST /api/classify-waste` — recebe um JSON com a propriedade `image` contendo uma imagem em data URL/base64 e retorna a classificação e recomendações.

## Acessibilidade e impacto

A proposta do EcoAcess Manaus é reduzir barreiras na compreensão das informações de reciclagem, combinando cores com sinais visuais e textuais. O projeto também incentiva hábitos de descarte responsável e a atenção à preservação ambiental de Manaus.

A menção a acessibilidade neste README descreve a intenção e os recursos presentes na interface; não representa uma certificação de conformidade WCAG nem substitui testes com tecnologias assistivas e pessoas usuárias.

## Estrutura principal

```text
.
├── assets/
│   └── banner-ecoacess-manaus.png
├── src/
│   ├── App.tsx
│   ├── index.css
│   └── main.tsx
├── .env.example
├── index.html
├── package.json
├── server.ts
└── vite.config.ts
```

## Contribuições

Sugestões e melhorias são bem-vindas. Para contribuir, abra uma *issue* descrevendo o problema ou a proposta. Alterações podem ser enviadas em um *pull request* com uma descrição clara do que foi modificado.

## Licença

Não foi identificado um arquivo de licença no repositório consultado. Até que uma licença seja adicionada, os direitos de uso e redistribuição não estão explicitamente concedidos.
