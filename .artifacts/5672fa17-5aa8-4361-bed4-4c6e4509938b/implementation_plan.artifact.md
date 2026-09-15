# Transformação Senac Beleza em Totem (Kiosk Mode)

O objetivo é transformar a base atual do aplicativo Senac Beleza em uma experiência de Totem de Autoatendimento, similar aos totens do Burger King (BK). Isso envolve uma interface imersiva, botões grandes e um fluxo de agendamento simplificado.

## User Review Required

> [!IMPORTANT]
> A interface será alterada para modo **Imersivo (Full Screen)**, escondendo as barras de status e navegação do sistema.
> O fluxo foi alterado: A etapa de **Unidade** foi removida e substituída por **Horários**.

## Mudanças no Fluxo de Autoatendimento

O fluxo agora seguirá esta ordem:
1.  **Tela de Boas-vindas** (Tocar para Iniciar).
2.  **Seleção de Serviço:** Barbearia, Cabeleireiro, Maquiagem, Design de Sobrancelhas.
3.  **Seleção de Horário:** Exibição de slots de tempo (Ex: 09:00, 10:00).
4.  **Identificação:** Inserção do Telefone para contato.
5.  **Confirmação Final.**

## Proposta Técnica

### [Component Name] Lógica de Agendamento

#### [MODIFY] [KioskActivity.java](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/main/java/com/example/petshop/KioskActivity.java)
- Alterar `Step.UNIT` para `Step.TIME`.
- Implementar a lógica de exibição de horários indisponíveis.
- Quando um horário for clicado, ele deve ser marcado visualmente (ex: cor cinza e desabilitado) antes de prosseguir ou para demonstração de estado.

#### [MODIFY] [item_totem_service.xml](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/main/res/layout/item_totem_service.xml)
- Adicionar suporte visual para estados desabilitados/indisponíveis (alteração de cor de fundo e alpha).

## Verification Plan

### Manual Verification
- Verificar se a tela de horários aparece após a escolha do serviço.
- Clicar em um horário e validar se ele se torna "indisponível" visualmente.
- Confirmar se o fluxo segue para o telefone após a seleção do horário válido.
