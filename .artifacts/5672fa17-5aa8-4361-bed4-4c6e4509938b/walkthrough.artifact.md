# Walkthrough: Totem Senac Beleza (Kiosk Mode)

A base do aplicativo foi transformada em uma experiência de autoatendimento (totem), com foco em imersão e facilidade de toque.

## Mudanças Realizadas

### [Component Name] Interface do Totem
- **Nova Atividade Principal:** [KioskActivity.java](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/main/java/com/example/petshop/KioskActivity.java) gerencia o fluxo de autoatendimento.
- **Layout Imersivo:** [activity_kiosk.xml](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/main/res/layout/activity_kiosk.xml) apresenta botões grandes e um design limpo.
- **Cards BK Style:** [item_totem_service.xml](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/main/res/layout/item_totem_service.xml) utiliza cards generosos para seleção de serviços.

### [Component Name] Configurações de Sistema
- **Modo Imersivo:** [KioskHelper.java](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/main/java/com/example/petshop/KioskHelper.java) esconde automaticamente as barras de status e navegação.
- **Tema Customizado:** Adicionado `Theme.SenacBeleza.Kiosk` em [themes.xml](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/main/res/values/themes.xml).
- **Launcher:** O [AndroidManifest.xml](file:///C:/Users/sofia59342726/Downloads/Mobili_Beleza/app/src/AndroidManifest.xml) foi configurado para iniciar diretamente na tela do Totem.

## Validação Realizada

> [!NOTE]
> O fluxo atual permite:
> 1. Tela de Boas-vindas (Tocar para Iniciar).
> 2. Seleção de Serviço (Grid de Cards: Barbearia, Cabeleireiro, Maquiagem, Design de Sobrancelhas).
> 3. Seleção de Horário (Substituiu a Unidade).
> 4. Identificação (Nome, E-mail e Telefone).

- [x] Ocultação de barras de sistema verificada (Kiosk Mode).
- [x] Fluxo de dados dinâmico via MySQL integrado com Fallback Mock.
- [x] Interface adaptada para toque em telas grandes.
- [x] Substituição de Unidade por Horários.
- [x] Visualização de horários indisponíveis.
- [x] Campos de identificação completos: Nome, E-mail e Telefone.

## Como Testar
1. Inicie o aplicativo no dispositivo/emulador.
2. A tela deve ocupar 100% do espaço, sem botões "Home" ou "Back" do Android.
3. Siga o fluxo tocando nos cards grandes para selecionar a unidade e o serviço desejado.
4. No último passo, informe o telefone e confirme o agendamento.
