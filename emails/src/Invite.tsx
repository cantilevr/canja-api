import { type Copy, type Language, Layout } from "./Layout.tsx";

export const inviteCopy: Record<Language, Copy> = {
  en: {
    subject: "You're invited to {{accountName}} on Canja",
    preview: "You can sign in now.",
    heading: "Welcome to Canja",
    body: "Hi {{name}}, you can now manage {{accountName}} on Canja. Use this button to sign in. It works once, for 7 days.",
    button: "Sign in to Canja",
    fallback: "If the button doesn't work, copy this address into your browser:",
    safety: "If you weren't expecting this, ignore this email.",
    footer: "Canja · You got this email because you were given access to an account on Canja.",
  },
  pt: {
    subject: "Tem um convite para {{accountName}} na Canja",
    preview: "Já pode entrar.",
    heading: "Boas-vindas à Canja",
    body: "Olá {{name}}, já pode gerir {{accountName}} na Canja. Use este botão para entrar. Funciona uma vez, durante 7 dias.",
    button: "Entrar na Canja",
    fallback: "Se o botão não funcionar, copie este endereço para o navegador:",
    safety: "Se não estava à espera deste email, ignore-o.",
    footer: "Canja · Recebeu este email porque recebeu um convite para uma conta na Canja.",
  },
};

export function Invite({ language }: { language: Language }) {
  return <Layout language={language} copy={inviteCopy[language]} />;
}
