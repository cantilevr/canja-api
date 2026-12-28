# notification: emails

Emails are written as React Email components, in `canja-api/emails/`, next to the code that sends them,
and built into templates the API fills.

| Email | Values |
|---|---|
| Sign-in | `name`, `link` |
| Invite | `name`, `accountName`, `link` |

- Each component takes its colours and sizes from `@cantilevr/canja-tokens`' TypeScript values. Colours
  are in hex, which every email client reads. Sizes are in rem, which not every one does, so `Layout.tsx`
  converts them to px, at 16px to the rem.
- Each component holds its copy in Portuguese and English, and placeholders for its values, such as
  `{{name}}` and `{{link}}`.
- `pnpm --dir emails build` runs `src/build.tsx`, which renders each email, per language, with React
  Email's `render`, and writes its HTML, its plain text (the heading kept as written, not in capitals)
  and its subject into `notification`'s
  resources: `templates/sign-in.pt.html`, `templates/sign-in.pt.txt`, `templates/sign-in.pt.subject`,
  and so on. React Email's `export` can't render one component per language or write a subject.
- CI builds them with `.github/actions/emails`, with the `read:packages` token for
  `@cantilevr/canja-tokens`, before `./gradlew check` and before each image is built; the check job
  also runs `pnpm --dir emails check` (Prettier and `tsc`).
- The built files aren't committed; the image's Gradle stage copies them in, so the image needs
  neither Node nor the token. They build on Node 26 (`emails`'s `engines`, `26.x`, which the action
  reads). Locally, `pnpm --dir emails install` (with a `read:packages` token in `~/.npmrc` for
  `@cantilevr/canja-tokens`), then `pnpm --dir emails build`, makes them before `./gradlew check`.
  Without them the API doesn't start: `MustacheEmailTemplates` loads every template when it starts.
- The API never runs JavaScript: `MustacheEmailTemplates` fills the built files. It escapes values
  in the HTML only; the plain text and the subject take them as they are.
- A test renders every email in both languages, so a missing placeholder or file fails CI.

## Their text

Both share one layout: Canja, the heading, the text, the button, the link written out for when the
button doesn't work, a safety line, and a footer. `canja-tokens`' `font.sans` and colours; email
clients don't load Geist, so they show the system font it falls back to.

| Part | Sign-in, English | Sign-in, Portuguese |
|---|---|---|
| Subject | Your link to sign in to Canja | O seu link para entrar na Canja |
| Preview line | It works for 15 minutes. | Funciona durante 15 minutos. |
| Heading | Sign in to Canja | Entrar na Canja |
| Text | Hi {{name}}, use this button to sign in. It works once, for 15 minutes. | Olá {{name}}, use este botão para entrar. Funciona uma vez, durante 15 minutos. |
| Button | Sign in to Canja | Entrar na Canja |
| Under it | If the button doesn't work, copy this address into your browser: | Se o botão não funcionar, copie este endereço para o navegador: |
| Safety | If you didn't ask to sign in, ignore this email. | Se não pediu para entrar, ignore este email. |
| Footer | Canja · You got this email because someone asked to sign in with this address. | Canja · Recebeu este email porque alguém pediu para entrar com este endereço. |

| Part | Invite, English | Invite, Portuguese |
|---|---|---|
| Subject | You're invited to {{accountName}} on Canja | Tem um convite para {{accountName}} na Canja |
| Preview line | You can sign in now. | Já pode entrar. |
| Heading | Welcome to Canja | Boas-vindas à Canja |
| Text | Hi {{name}}, you can now manage {{accountName}} on Canja. Use this button to sign in. It works once, for 7 days. | Olá {{name}}, já pode gerir {{accountName}} na Canja. Use este botão para entrar. Funciona uma vez, durante 7 dias. |
| Button | Sign in to Canja | Entrar na Canja |
| Under it | If the button doesn't work, copy this address into your browser: | Se o botão não funcionar, copie este endereço para o navegador: |
| Safety | If you weren't expecting this, ignore this email. | Se não estava à espera deste email, ignore-o. |
| Footer | Canja · You got this email because you were given access to an account on Canja. | Canja · Recebeu este email porque recebeu um convite para uma conta na Canja. |
