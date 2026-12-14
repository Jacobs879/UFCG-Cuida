# Especificação Formal em Alloy — UFCG Cuida

O modelo formal do sistema **UFCG Cuida** representa a estrutura de domínio e os invariantes críticos de negócio e privacidade, utilizando lógica de primeira ordem e álgebra relacional no **Alloy Analyzer**.

O código foi **modularizado**: os arquivos do diretório [`modules/`](./modules) contêm apenas as assinaturas (`sig`), enquanto o arquivo principal [`main.als`](./main.als) concentra os fatos (`fact`), predicados (`pred`), asserções (`assert`) e comandos de verificação (`run`/`check`). Para analisar o modelo, abra o `main.als` no Alloy Analyzer — os módulos são carregados automaticamente pelos comandos `open`.

## Estrutura de arquivos

```text
formal-spec/
├── main.als                  # Fatos, predicados, asserções e comandos (run/check)
└── modules/
    ├── campus.als            # Campus (9 campi) e GeoLocation
    ├── notification.als      # Notification e CanMarkAsRead
    ├── report.als            # Category, Report e CanDeleteReport
    ├── status.als            # Status, StatusChange e CanTransition
    └── user.als              # InstitutionalEmail, Name, RegistrationNumber, Role e User
```

`main.als` declara o módulo `ufcg_cuida` e importa os módulos de domínio, além de `util/boolean` (usado pelo campo `showFirstName`):

```alloy
module ufcg_cuida

open modules/campus
open modules/notification
open modules/report
open modules/status
open modules/user
open util/boolean
```

## 1. Assinaturas (`sig`)

### `modules/user.als`

- `InstitutionalEmail`, `Name`, `RegistrationNumber`: tipos atômicos para e-mail institucional, primeiro nome e matrícula/SIAPE opcional.
- `Role` (`UserRole`, `TriageRole`): os dois perfis de acesso previstos nos requisitos.
- `User`: possui `email`, `firstName`, `registrationNumber: lone RegistrationNumber` e `role`.

### `modules/campus.als`

- `Campus`: as nove unidades/campi reais da UFCG (`CampinaGrande`, `CampinaGrandeCCBS`, `Cajazeiras`, `Sousa`, `SousaCentro`, `Patos`, `Cuite`, `Sume`, `Pombal`).
- `GeoLocation`: abstrai uma coordenada geográfica e os campi em cujo perímetro permitido (até 100 m) ela se encontra (`withinPerimeterOf: set Campus`).

### `modules/report.als`

- `Category`: as seis categorias de problemas de infraestrutura previstas no `RF-02` (`BanheirosHigiene`, `Iluminacao`, `AguaInstalacoes`, `Equipamentos`, `Acessibilidade`, `EstruturaMobiliario`).
- `Report`: representa um relato com `author`, `campus`, `category`, `location: one GeoLocation`, `status`, flag `showFirstName`, campo público `publicAuthor: lone Name`, conjunto de apoiadores `supporters: set User` e histórico `history: seq StatusChange`.
- `CanDeleteReport[actor, r]`: predicado de autorização que restringe a exclusão de um relato ao próprio autor ou à equipe de triagem (`TriageRole`).

### `modules/status.als`

- `Status`: os cinco estados possíveis de um relato (`Recebido`, `EmAnalise`, `Encaminhado`, `Resolvido`, `Rejeitado`) previstos no `RF-08`.
- `StatusChange`: registra o ator responsável (`actor`) e o novo status (`newStatus`) da triagem.
- `CanTransition[from, to]`: predicado auxiliar que define a tabela de transições válidas entre estados.

### `modules/notification.als`

- `Notification`: representa o aviso enviado ao `recipient` quando o `report` muda para `targetStatus`, com flag de leitura `read: one Bool`.
- `CanMarkAsRead[actor, n]`: predicado de autorização garantindo que apenas o destinatário pode marcar a notificação como lida.

## 2. Fatos (`fact`) em `main.als`

- `UniqueEmails`: impede que dois usuários distintos compartilhem o mesmo e-mail institucional (`RF-01`, `RNF/SEG-05`).
- `UniqueNotifications`: impede notificações duplicadas para o mesmo relato e o mesmo status de destino.
- `ValidNotificationsOnly`: garante que toda notificação é destinada ao autor do relato e corresponde a uma mudança de status realmente registrada no histórico.
- `PublicPrivacyRule`: garante o cumprimento do `RF-05`, `RNF/SEG-05` e `RNF/LEG-08` (LGPD) — se `showFirstName = False`, `publicAuthor` é obrigatoriamente vazio; caso contrário, exibe apenas o primeiro nome. Os campos `email` e `registrationNumber` nunca são modelados na visão pública de `Report`.
- `OnlyTriageUpdatesStatus`: garante o `RF-08`, restringindo qualquer `StatusChange` a usuários com perfil `TriageRole`.
- `HistoryOwnership`: garante integridade referencial de cada `StatusChange` com exatamente um `Report` e impede registros repetidos na sequência.
- `NotificationOnStatusChange`: formaliza o `RF-10`, assegurando a emissão de notificação para o autor do relato sempre que houver mudança de situação.
- `StatusChronology`: mantém o status `Recebido` enquanto o histórico está vazio e, havendo histórico, exige que o status atual seja o do último registro.
- `StrictStatusWorkflow`: garante que a primeira mudança parte de `Recebido` e que cada transição subsequente obedece à tabela `CanTransition` definida em `modules/status.als`.
- `ReportWithinCampusPerimeter`: garante o `RF-03`, assegurando que todo relato esteja geograficamente associado ao perímetro permitido (até 100 m) do campus selecionado.

## 3. Predicados e comandos de simulação (`pred` e `run`)

- `ShowValidSystem`: instancia um cenário com relatos anônimos e identificados, apoios coletivos (`RF-12`) e histórico de triagem (`run ... for 4`).
- `ShowSimpleSystem`: cenário enxuto para visualização limpa do modelo, com exatamente um relato identificado (`#Report = 1`), um apoio, no máximo três usuários e exatamente uma notificação (`run ... for 3`).

## 4. Asserções e verificações (`assert` e `check`)

- `RegularUsersNeverChangeStatus`: verifica que usuários comuns (`UserRole`) nunca alteram a situação de relatos.
- `NoNotificationsWithoutHistory`: verifica que relatos sem histórico de triagem não possuem notificações.
- `ConcludedReportsWereAnalyzed`: verifica que relatos `Resolvido` ou `Rejeitado` passaram por `EmAnalise`.
- `ResolvedAlwaysAnalyzed`: verifica que todo relato `Resolvido` passou por `EmAnalise`.
- `TerminalStatesAreFinal`: verifica que `Resolvido` e `Rejeitado` são estados finais, sem transições posteriores.
- `ExactNotificationCount`: verifica que a quantidade de notificações é igual à de mudanças de status.
- `AnonymousReportsNeverExposeName`: verifica que relatos com `showFirstName = False` nunca preenchem `publicAuthor`.
- `AllReportsWithinCampusPerimeter`: verifica que nenhum relato existe fora do perímetro permitido do seu campus.
- `RegularUserCannotDeleteOthersReport`: verifica que usuários comuns não podem excluir relatos de terceiros (`CanDeleteReport`).
- `OnlyAuthorCanMarkNotificationAsRead`: verifica que apenas o autor do relato (destinatário) pode marcar sua notificação como lida (`CanMarkAsRead`).

Todas as asserções são verificadas com escopo `for 6` por meio dos respectivos comandos `check` em `main.als`.

## 5. Alinhamento com a implementação atual

- **9 campi reais e cerca geográfica de 100 m:** reflete exatamente as 9 entradas de `Campus` no backend/map-service (`CAMPINA_GRANDE`, `CAMPINA_GRANDE_CCBS`, `CAJAZEIRAS`, `SOUSA`, `SOUSA_CENTRO`, `PATOS`, `CUITE`, `SUME`, `POMBAL`) e a validação de distância máxima de 100 m em `ReportInputHelper`.
- **Exclusão de relatos e leitura de notificações:** `CanDeleteReport` e `CanMarkAsRead` espelham respectivamente `ReportService.deleteReport` e `NotificationService.markAsRead`.
- **Resumo estatístico (`GET /api/reports/summary`):** retorna apenas contagens agregadas por `ReportStatus` sem expor identificadores pessoais, preservando o mesmo invariante de privacidade formalizado em `PublicPrivacyRule`.
- **Diferença intencional no fluxo de estados:** `StrictStatusWorkflow` e `CanTransition` modelam o fluxo ideal/estrito de triagem (`Recebido -> EmAnalise -> Encaminhado/Resolvido/Rejeitado`), enquanto a implementação atual em `ReportService.updateStatus` mantém flexibilidade operacional para a equipe de triagem registrar qualquer novo status diretamente caso necessário.
- **Escopo fora do modelo formal:** melhorias puramente visuais e de usabilidade no frontend (dropdown `CustomSelect`, busca textual, cards de resumo, botão "Ver no mapa", drag-and-drop de foto, modal do Guia do Campus e layout da tela de login) não alteram os invariantes de domínio e, por isso, permanecem fora da especificação Alloy.
