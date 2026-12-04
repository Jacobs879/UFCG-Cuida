# Especificação Formal em Alloy — UFCG Cuida

O modelo formal em [`ufcg_cuida.als`](./ufcg_cuida.als) representa a estrutura de domínio e os invariantes críticos de negócio e privacidade do sistema **UFCG Cuida**, utilizando lógica de primeira ordem e álgebra relacional no **Alloy Analyzer**.

## 1. Assinaturas (`sig`)

- `InstitutionalEmail`, `Name`: tipos atômicos para e-mail institucional e primeiro nome.
- `Role` (`UserRole`, `TriageRole`): os dois perfis de acesso previstos nos requisitos.
- `Campus`: os sete campi da UFCG (`CampinaGrande`, `Cajazeiras`, `Sousa`, `Patos`, `Cuite`, `Sume`, `Pombal`).
- `Category`: as seis categorias de problemas de infraestrutura previstas no `RF-02`.
- `Status`: os cinco estados possíveis de um relato (`Recebido`, `EmAnalise`, `Encaminhado`, `Resolvido`, `Rejeitado`) previstos no `RF-08`.
- `User`: possui `email`, `firstName` e `role`.
- `StatusChange`: registra o ator responsável (`actor`) e o novo status (`newStatus`) da triagem.
- `Report`: representa um relato com `author`, `campus`, `category`, `status`, flag `showFirstName`, campo público `publicAuthor: lone Name`, conjunto de apoiadores `supporters: set User` e histórico `history: set StatusChange`.
- `Notification`: representa o aviso enviado ao `recipient` quando o `report` muda para `targetStatus`.

## 2. Fatos (`fact`)

- `UniqueEmails`: impede que dois usuários distintos compartilhem o mesmo e-mail institucional (`RF-01`).
- `PublicPrivacyRule`: garante o cumprimento do `RF-05`, `RNF/SEG-05` e `RNF/LEG-08` (LGPD) — se `showFirstName = False`, `publicAuthor` é obrigatoriamente vazio; caso contrário, exibe apenas o primeiro nome. O campo `email` nunca é modelado na visão pública de `Report`.
- `OnlyTriageUpdatesStatus`: garante o `RF-08`, restringindo qualquer `StatusChange` a usuários com perfil `TriageRole`.
- `HistoryOwnership`: garante integridade referencial de cada `StatusChange` com exatamente um `Report`.
- `NotificationOnStatusChange`: formaliza o `RF-10`, assegurando a emissão de notificação para o autor do relato sempre que houver mudança de situação.
- `InitialStatusConsistency`: garante a pós-condição do `RF-02`, mantendo o status `"Recebido"` antes da atuação da equipe de triagem.

## 3. Predicados e Asserções (`pred` e `assert`)

- `ShowValidSystem`: instancia um cenário com relatos anônimos e identificados, apoios coletivos (`RF-12`) e histórico de triagem.
- `NoIdentityLeakWhenAnonymous`: verifica que nenhum relato marcado como anônimo expõe o nome do autor.
- `OnlyTriageChangesStatus`: verifica que usuários comuns não alteram a situação de relatos.
- `AuthorAlwaysNotified`: verifica que toda mudança de status resulta em notificação para o autor.
- `UniqueSupportersSet`: verifica a semântica de conjunto (`set User`) para impedir votos duplicados no `RF-12`.
