# LEIA-ME DA EQUIPE (este arquivo e `equipe/` não ficam no repositório final)

Material interno: prompts, fichas, planos e regras das IAs. Ele vem no primeiro clone para vocês, mas **não deve ficar no repositório que o professor avalia**. A remoção é feita por **quem fizer o primeiro commit**; o material continua no computador de todos.

## Logo depois de clonar (todos, obrigatório)
```bash
git clone https://github.com/MiguelitioDev/mars-quest-project.git
cd mars-quest-project
bash tools/material-equipe.sh guardar
```
Isso cria `.material-equipe/` (ignorado pelo Git) com uma cópia do material. Sem isso, o `git pull` pode apagar os arquivos do seu computador depois da limpeza.

## Antes do seu primeiro commit
1. Fique na branch principal e atualize: `git switch main` e `git pull --rebase`
2. Se `equipe/` ainda estiver no repositório (`git ls-files equipe | head -1` mostra algo), **você é o primeiro**:
   ```bash
   bash tools/material-equipe.sh limpeza
   git push
   ```
   O script faz o commit `chore: remove material interno da equipe do repositório`, mantém os arquivos no seu PC e acrescenta as linhas ao `.gitignore`.
3. Se já foi feito por outra pessoa, não faça nada além de `bash tools/material-equipe.sh atualizar`.

## Sempre
- **Use `bash tools/material-equipe.sh atualizar` no lugar de `git pull`.** Ele guarda, atualiza e restaura.
- Se os arquivos sumirem: `bash tools/material-equipe.sh restaurar`.
- Não edite o material interno esperando que os outros recebam: ele já não é versionado. Mudanças de regra ou contrato vão por mensagem no grupo, e os contratos públicos (`docs/CONTRATO_*.md`) continuam no repositório.

## O que fica no repositório para o professor
`README.md`, `docs/` (contratos, assets, decisões, relatório), `fases/`, `tools/`, `.github/`, `.gitignore`, `.editorconfig`, `.gitattributes`.

## Atenção
- Arquivos removidos **continuam existindo no histórico** do Git de um repositório público. Quem abrir os commits antigos consegue vê-los. Se quiserem que eles nunca apareçam, o material interno precisa ficar fora do repositório (repositório privado à parte ou pasta compartilhada).
- Privacidade: o seu e-mail aparece em todo commit público. Use o e-mail `noreply` do GitHub (GitHub → Settings → Emails → "Keep my email addresses private") e configure `git config user.email "<id>+<usuario>@users.noreply.github.com"`.
