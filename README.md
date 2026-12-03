# Meu Diário de Viagens

Aplicativo Android (Java) para registrar locais visitados, com foto, localização GPS, data e observações.

Projeto da disciplina de Programação III — Sistemas de Informação, UEMG Unidade Passos.

**Aluno:** João Victor Neves de Souza Mateus Dizaró

## Funcionalidades
- Cadastro, listagem, edição e exclusão de viagens (CRUD com SQLite)
- Foto tirada pela câmera do aparelho, salva no armazenamento do app
- Captura da localização (latitude e longitude) pelo GPS
- Data registrada automaticamente
- Validação dos campos obrigatórios

## Recursos do aparelho utilizados
- Câmera (`ACTION_IMAGE_CAPTURE` + `FileProvider`)
- GPS (`LocationManager` + permissões de localização)

## Estrutura
- `Model/ViagemModel` — dados da viagem
- `DAO/ViagemDAO` — acesso ao banco SQLite
- `MainActivity` — lista de viagens e menu de exclusão
- `Viagens` — tela de cadastro e edição

## Como executar
1. Abrir o projeto no Android Studio
2. Rodar em um emulador ou celular com Android 6.0 (API 23) ou superior
3. Permitir câmera e localização quando solicitado