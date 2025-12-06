# Lembrete de Rotinas - Android Automotive App

> **Sobre este Projeto**: Este projeto foi desenvolvido para demonstrar experiência prática com Android Automotivo, ilustrando conceitos fundamentais e diferenças em relação ao desenvolvimento Android Mobile tradicional.

Aplicativo Android Automotive para gerenciar lembretes de rotina que são exibidos quando o motorista entra no carro.

## Android Mobile vs Android Automotivo

### Principais Diferenças

**Android Automotivo** é uma plataforma especializada para veículos, com arquitetura e requisitos distintos do Android Mobile:

- **Car Connection State API**: Detecta estados de conexão do veículo (estacionado, dirigindo, etc.) - essencial para apps automotivos
- **Restrições de Segurança**: Apps devem seguir diretrizes rigorosas de distração do motorista (Driver Distraction Guidelines)
- **Sistema de Notificações**: Notificações devem ser não-intrusivas e adequadas para uso durante a condução
- **Ciclo de Vida**: Apps precisam lidar com estados específicos do veículo, não apenas do dispositivo
- **Permissões Específicas**: Requerem permissões automotivas específicas além das permissões padrão do Android
- **Otimização de Recursos**: Foco em eficiência energética e desempenho, considerando limitações de hardware automotivo

Este projeto demonstra a implementação prática desses conceitos através de um sistema de lembretes contextual que responde ao estado de conexão do veículo.

## Funcionalidades

- ✅ **Lembretes Sempre Ativos**: Lembretes que são sempre exibidos quando você entra no carro
- ✅ **Lembretes por Horário**: Lembretes baseados em horário específico e dias da semana
- ✅ **Lembretes por Localização**: Lembretes que são exibidos quando você está próximo de uma localização específica
- ✅ **Notificações**: Sistema de notificações para exibir os lembretes
- ✅ **Interface Intuitiva**: Interface Material Design para gerenciar os lembretes

## Estrutura do Projeto

```
automotive/
├── src/main/java/com/aronalvarenga/lembretederotinas/
│   ├── data/
│   │   ├── model/          # Modelos de dados (Reminder, ReminderType)
│   │   ├── dao/            # Data Access Objects (Room)
│   │   ├── database/       # Configuração do banco de dados Room
│   │   └── repository/     # Repositório de dados
│   ├── service/            # Serviços (CarConnectionService, NotificationService, ReminderManager)
│   ├── receiver/           # BroadcastReceivers
│   ├── ui/                 # UI Components (ViewModel, Adapter)
│   └── MainActivity.kt     # Activity principal
└── src/main/res/
    ├── layout/             # Layouts XML
    └── values/             # Strings, temas, etc.
```

## Como Usar

### 1. Adicionar um Lembrete

1. Abra o aplicativo
2. Toque no botão "+" (FAB) no canto inferior direito
3. Digite o título e descrição do lembrete
4. Escolha o tipo de lembrete:
   - **Sempre**: Sempre será exibido quando entrar no carro
   - **Por Horário**: Configure o horário e os dias da semana
   - **Por Localização**: Usa sua localização atual

### 2. Gerenciar Lembretes

- **Ativar/Desativar**: Use o switch em cada lembrete
- **Editar**: Toque no botão "Editar"
- **Excluir**: Toque no botão "Excluir"

### 3. Testar Notificações

Toque no botão "Testar Notificação" para simular a entrada no carro e verificar os lembretes ativos.

## Permissões Necessárias

- `ACCESS_FINE_LOCATION`: Para lembretes baseados em localização
- `ACCESS_COARSE_LOCATION`: Para localização aproximada
- `POST_NOTIFICATIONS`: Para exibir notificações
- `FOREGROUND_SERVICE`: Para o serviço em background
- `FOREGROUND_SERVICE_LOCATION`: Para serviços de localização em foreground

## Tecnologias Utilizadas

- **Kotlin**: Linguagem de programação
- **Room**: Banco de dados local
- **Material Design Components**: Interface do usuário
- **Google Play Services Location**: Serviços de localização
- **Coroutines**: Programação assíncrona
- **Lifecycle Components**: Gerenciamento de ciclo de vida
- **ViewBinding**: Binding de views

## Requisitos

- Android SDK 28 (Android 9.0) ou superior
- Android Automotive OS
- Permissões de localização e notificações

## Como Compilar

1. Clone o repositório
2. Abra o projeto no Android Studio
3. Sincronize as dependências do Gradle
4. Compile e instale no dispositivo Android Automotive

## Notas de Desenvolvimento

- O serviço `CarConnectionService` detecta quando o carro é conectado e verifica os lembretes
- Os lembretes são armazenados localmente usando Room Database
- As notificações são exibidas através do `NotificationService`
- O `ReminderManager` gerencia a lógica de quando exibir cada lembrete baseado em tipo, horário e localização

## Melhorias Futuras

- [ ] Integração com Android Car Connection State API
- [ ] Suporte a múltiplas localizações por lembrete
- [ ] Repetição de lembretes
- [ ] Categorias de lembretes
- [ ] Sincronização com nuvem
- [ ] Comandos de voz

## Licença

Este projeto é um exemplo educacional para desenvolvimento Android Automotive.

