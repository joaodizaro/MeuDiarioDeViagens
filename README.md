# Meu Diário de Viagens

### Diário de viagens em Android nativo, com foto, localização GPS e mapa

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![OpenStreetMap](https://img.shields.io/badge/osmdroid-7EBC6F?style=for-the-badge&logo=openstreetmap&logoColor=white)

![Status](https://img.shields.io/badge/status-conclu%C3%ADdo-blue?style=for-the-badge)
![Tipo](https://img.shields.io/badge/tipo-Acad%C3%AAmico-blueviolet?style=for-the-badge)
![Origem](https://img.shields.io/badge/origem-UEMG_%E2%80%94_Programa%C3%A7%C3%A3o_III-0B5CA8?style=for-the-badge)

---

## Sobre o Projeto

O **Meu Diário de Viagens** é o trabalho final individual da disciplina de **Programação III** (Sistemas de Informação, UEMG, Unidade Passos). Entre os temas sugeridos no enunciado, a escolha foi o **Diário de viagens**, e a pergunta que guiou o projeto foi: **como registrar os lugares visitados de um jeito simples, com foto, localização e anotações, e depois rever tudo no mapa?**

O aplicativo permite cadastrar uma viagem com o nome do local, observações, uma foto tirada na hora e as coordenadas do GPS. A data é registrada automaticamente. As viagens aparecem em uma lista, podem ser editadas, excluídas ou compartilhadas com outros aplicativos e também podem ser vistas em um mapa, com um marcador em cada lugar que teve a localização capturada. Tudo é guardado em SQLite, e as fotos ficam no armazenamento privado do aparelho.

O projeto percorre o ciclo completo de um app nativo: modelagem de dados (Model e DAO), persistência com `SQLiteOpenHelper`, permissões em tempo de execução, uso da câmera e do GPS, mapa com a biblioteca osmdroid e uma interface em Views tradicionais, com identidade visual própria.

---

## Escopo e Entregas

| Entrega | Descrição | Status |
| --- | --- | --- |
| CRUD de viagens | Cadastro, listagem, edição e exclusão (que também apaga o arquivo da foto) com SQLite (Model e DAO) | Concluído |
| Foto da viagem | Câmera do sistema com `FileProvider`, foto salva no armazenamento do app e mostrada no formulário com a rotação corrigida | Concluído |
| Localização GPS | Botão que pede a permissão e captura latitude e longitude pelo `LocationManager` | Concluído |
| Mapa das viagens | Tela com osmdroid e um marcador para cada viagem que tem GPS | Concluído |
| Validação e mensagens | Campos obrigatórios com aviso no próprio campo e `Toast` ao salvar, atualizar e excluir | Concluído |
| Identidade visual | Paleta própria, cabeçalho, campos com borda arredondada, botões coloridos e tela de cadastro com rolagem | Concluído |
| Lista informativa | Cada item mostra local, data e se a viagem tem foto e GPS | Concluído |
| Compartilhamento | Menu de contexto com **Compartilhar viagem**: envia texto, link do local no mapa e a foto por qualquer aplicativo instalado | Concluído |
| Ícone do aplicativo | Ícone adaptativo próprio, gerado com o Image Asset do Android Studio | Concluído |

---

## Sumário

- [Sobre o Projeto](#sobre-o-projeto)
- [Escopo e Entregas](#escopo-e-entregas)
- [Requisitos do Projeto](#requisitos-do-projeto)
- [Fluxo da Aplicação](#fluxo-da-aplicação)
- [Telas do Aplicativo](#telas-do-aplicativo)
- [Tecnologias](#tecnologias)
- [Arquitetura e Estrutura de Pastas](#arquitetura-e-estrutura-de-pastas)
- [Modelagem do Banco de Dados](#modelagem-do-banco-de-dados)
- [Funcionalidades em Detalhe](#funcionalidades-em-detalhe)
- [Permissões](#permissões)
- [Decisões de Arquitetura e UX](#decisões-de-arquitetura-e-ux)
- [Histórico de Desenvolvimento](#histórico-de-desenvolvimento)
- [Limitações Conhecidas](#limitações-conhecidas)
- [Como Executar](#como-executar)
- [Possíveis Melhorias Futuras](#possíveis-melhorias-futuras)
- [Créditos](#créditos)
- [Autor](#autor)

---

## Requisitos do Projeto

| Requisito do enunciado | Como o app atende |
| --- | --- |
| Aplicação Java com os recursos vistos em aula | Activities, `ListView` com `ArrayAdapter`, `SQLiteOpenHelper` com Model e DAO, `Intent` com objeto `Serializable`, menu de contexto, `Toast`, `Intent` de compartilhamento, permissões em tempo de execução, câmera com `FileProvider`, `LocationManager` e osmdroid, no mesmo padrão dos projetos da disciplina |
| Usar recursos do equipamento (giroscópio, câmera, microfone, GPS, internet) | **Câmera** (foto da viagem), **GPS** (latitude e longitude) e **internet** (mapa osmdroid, que baixa os mapas do OpenStreetMap) |
| Tema à escolha: Diário de viagens | Registrar locais visitados com fotografia, localização GPS, data e observações |
| Entrega via GitHub, individual | Repositório [joaodizaro/MeuDiarioDeViagens](https://github.com/joaodizaro/MeuDiarioDeViagens) |

**Requisitos técnicos do app:** Android 6.0 (API 23) ou superior, Java, Android Studio com Gradle Kotlin DSL.

---

## Fluxo da Aplicação

```
Interface (Activities)
  MainActivity ──────> Viagens ──────> Câmera do sistema (foto)
   (lista)            (cadastro e        LocationManager (GPS)
       │               edição)
       └──────────> MapaViagens
                     (mapa osmdroid)
        │                 │
        └────────┬────────┘
                 v
Persistência
  ViagemDAO (SQLiteOpenHelper) ── tabela viagens
  Fotos .jpg no armazenamento privado do app
```

**Navegação entre telas:**

```
Lista de viagens (MainActivity)
   ├── "+ Nova viagem" ................ Viagens (modo cadastro)
   ├── toque em uma viagem ............ Viagens (modo edição, objeto enviado por Intent)
   ├── toque longo em uma viagem ...... menu "Compartilhar viagem" e "Deletar viagem"
   └── "Ver no mapa" .................. MapaViagens
```

---

## Telas do Aplicativo

![Lista de viagens](screenshots/lista_viagens.jpg)

Lista de viagens: cabeçalho, botões de nova viagem e de mapa, e cada item com local, data e indicação de foto e GPS.

![Cadastro de uma nova viagem](screenshots/nova_viagem.jpg)

Cadastro: campos de local e observações, botão para tirar foto, botão para capturar a localização e botão de salvar.

![Viagem com foto e localização](screenshots/viagem_com_foto_e_gps.jpg)

Edição de uma viagem com a foto e as coordenadas já capturadas.

![Mapa com as viagens](screenshots/mapa_viagens.jpg)

Mapa com um marcador em cada viagem que tem localização salva.

---

## Tecnologias

| Ferramenta | Uso no projeto |
| --- | --- |
| Java | Linguagem do aplicativo |
| Android SDK | Activities, permissões, ciclo de vida e `Intent` |
| SQLite (`SQLiteOpenHelper`) | Persistência das viagens |
| `ListView` e `ArrayAdapter` | Lista de viagens e menu de contexto para exclusão |
| Câmera do sistema e `FileProvider` | Foto da viagem salva em arquivo, sem expor o caminho |
| `LocationManager` | Latitude e longitude pelo GPS |
| `Intent` (`ACTION_SEND`) e seletor de aplicativos | Compartilhamento do texto e da foto da viagem |
| osmdroid 6.1.10 (OpenStreetMap) | Mapa com marcadores das viagens |
| `ExifInterface` | Leitura da rotação da foto, para exibi-la em pé |
| Material Components | Botões arredondados e tema do aplicativo |
| XML (`shape`, cores e strings) | Identidade visual: fundos dos campos, paleta e textos |
| Image Asset (ícone adaptativo) | Ícone do aplicativo na tela inicial |

---

## Arquitetura e Estrutura de Pastas

O projeto usa Views tradicionais em XML, sem Jetpack Compose e sem bibliotecas de injeção de dependência. As telas conversam com o banco por uma classe DAO, e os dados trafegam por um Model `Serializable`.

```
MeuDiarioDeViagens/
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       ├── java/br/edu/uemg/meudiariodeviagens/
│       │   ├── MainActivity.java      # lista de viagens, menu de exclusão e botão do mapa
│       │   ├── Viagens.java           # cadastro e edição, foto e GPS
│       │   ├── MapaViagens.java       # mapa osmdroid com os marcadores
│       │   ├── Model/
│       │   │   └── ViagemModel.java   # dados da viagem (Serializable)
│       │   └── DAO/
│       │       └── ViagemDAO.java     # SQLiteOpenHelper com o CRUD
│       └── res/
│           ├── layout/    # activity_main, activity_viagens, activity_mapa
│           ├── drawable/  # bg_campo, bg_foto
│           ├── mipmap-*/  # ícone do aplicativo
│           ├── values/    # colors, strings, themes
│           └── xml/       # file_paths.xml (FileProvider)
├── screenshots/            # capturas de tela usadas neste README
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Modelagem do Banco de Dados

Banco `diarioviagens`, criado por `ViagemDAO` (`SQLiteOpenHelper`, versão 1), com uma única tabela.

### `viagens`

| Coluna | Tipo | Observação |
| --- | --- | --- |
| `id` | INTEGER | chave primária, autoincremento |
| `local` | TEXT | nome do lugar visitado, obrigatório |
| `observacoes` | TEXT | anotações da viagem, obrigatório |
| `data` | TEXT | `dd/MM/yyyy`, preenchida automaticamente no cadastro |
| `latitude` | REAL | padrão 0 (0 significa que o GPS não foi capturado) |
| `longitude` | REAL | padrão 0 |
| `caminhofoto` | TEXT | caminho do arquivo `.jpg` no armazenamento privado, vazio se não houver foto |

As colunas de latitude, longitude e foto já existem desde a primeira versão do banco, para que a câmera e o GPS pudessem ser acrescentados sem alterar a estrutura. A lista é consultada em ordem decrescente de `id`, então a viagem mais recente aparece primeiro.

---

## Funcionalidades em Detalhe

### Cadastro e edição

- O botão **+ Nova viagem** abre a tela de cadastro, com o título "Nova viagem".
- Tocar em uma viagem da lista abre a mesma tela em modo de edição ("Editar viagem"). O objeto inteiro viaja por `Intent`, e o botão passa a se chamar **Atualizar**.
- Os campos de local e observações são obrigatórios. Se algum estiver vazio, o aviso aparece no próprio campo (`setError`) e nada é salvo.
- Ao salvar ou atualizar, um `Toast` confirma a ação.
- A tela tem rolagem (`ScrollView`), para o botão de salvar continuar acessível em telas pequenas e com o teclado aberto.

### Foto

| Ação | O que acontece |
| --- | --- |
| Tocar em **Tirar foto** | O app cria um arquivo vazio na pasta de imagens do app e entrega o endereço dele à câmera do sistema por `FileProvider` |
| Foto confirmada | O caminho do arquivo é guardado na viagem e a imagem é mostrada na tela |
| Exibição | A imagem é reduzida para não pesar na memória e girada conforme a informação de rotação gravada no arquivo (`ExifInterface`) |
| Abrir uma viagem já salva | A foto é carregada novamente a partir do caminho salvo no banco |
| Excluir a viagem | O arquivo da foto é apagado do armazenamento do app antes de o registro sair do banco |

### Localização GPS

| Ação | O que acontece |
| --- | --- |
| Tocar em **Pegar localização** | O app verifica a permissão de localização precisa e, se necessário, pede ao usuário |
| Permissão concedida | O `LocationManager` solicita a posição ao GPS e o texto muda para "Buscando localização..." |
| Posição recebida (`onLocationChanged`) | Latitude e longitude são guardadas na viagem e mostradas na tela, e as atualizações são interrompidas |
| GPS desligado | Um `Toast` pede ao usuário que ative o GPS do aparelho |
| Permissão negada | Um `Toast` avisa que a permissão foi negada |

### Lista de viagens

- Cada item mostra o local, a data e, quando existirem, as indicações **GPS** e **Foto**.
- Tocar abre a edição. Segurar o dedo abre o menu de contexto com **Compartilhar viagem** e **Deletar viagem**. A exclusão apaga também o arquivo da foto, e um `Toast` confirma a ação.

### Compartilhamento

- No menu de contexto, **Compartilhar viagem** monta uma mensagem com o local, a data, as observações e, quando há GPS, um link do OpenStreetMap com as coordenadas.
- Se a viagem tem foto, a imagem segue junto, entregue ao outro aplicativo pelo `FileProvider`. Sem foto, vai só o texto.
- O envio usa um `Intent` `ACTION_SEND` com o seletor do sistema, então funciona com mensagens, e-mail e redes sociais.

### Mapa

- O botão **Ver no mapa** abre a tela `MapaViagens`, que usa o osmdroid com os mapas do OpenStreetMap.
- Cada viagem que tem latitude e longitude salvas ganha um marcador. Tocar no marcador mostra o nome do local e a data.
- O mapa abre centralizado na viagem mais recente que tem GPS. Se nenhuma tiver, um `Toast` avisa que não há viagens com localização.
- O mapa precisa de conexão com a internet para carregar as imagens.

---

## Permissões

| Permissão | Para que serve |
| --- | --- |
| `ACCESS_FINE_LOCATION` | Localização precisa pelo GPS (pedida em tempo de execução) |
| `ACCESS_COARSE_LOCATION` | Solicitada junto com a anterior, como o Android exige |
| `INTERNET` | Baixar as imagens do mapa |
| `ACCESS_NETWORK_STATE` | Verificar o estado da conexão, usada pelo osmdroid |

O app **não** declara a permissão de câmera: ele abre a câmera do próprio sistema para tirar a foto, e o arquivo é gravado no armazenamento privado do app, que também não exige permissão de armazenamento.

---

## Decisões de Arquitetura e UX

| Decisão | Motivo |
| --- | --- |
| `SQLiteOpenHelper` com Model e DAO | Segue o padrão visto em aula e mantém o projeto sem dependências extras |
| Colunas de GPS e foto criadas desde o início | Permitiram acrescentar câmera e GPS em etapas, sem migrar o banco |
| A mesma tela para cadastrar e editar | Reaproveita o layout e o código de validação; o texto do botão e o título indicam o modo |
| Foto salva em arquivo e só o caminho no banco | Evita guardar imagens grandes no SQLite e deixa a leitura da lista rápida |
| Fotos no armazenamento privado do app (`getExternalFilesDir`) | Não exige permissão de armazenamento e evita problemas de Scoped Storage |
| `FileProvider` | Entrega à câmera um endereço seguro do arquivo, sem a exceção de exposição de URI |
| Compartilhamento por `ACTION_SEND` | Reaproveita o `FileProvider` já usado na câmera e deixa o usuário escolher o aplicativo, sem depender de nenhum serviço específico |
| Correção de rotação com `ExifInterface` | A câmera guarda a orientação dentro do arquivo; sem a leitura, as fotos tiradas em pé apareciam deitadas. Esse recurso não foi visto em aula e foi usado apenas para corrigir esse defeito |
| Mapa com osmdroid | É a biblioteca de mapas usada nos projetos da disciplina e não exige chave de API |
| Marcadores só para viagens com GPS | A coordenada 0, 0 indica que a localização não foi capturada e não deve aparecer no mapa |
| Tema claro fixo | A paleta foi desenhada para fundo claro; o modo escuro do aparelho deixava o texto ilegível |
| Textos e cores em `strings.xml` e `colors.xml` | Centraliza a identidade visual e facilita ajustes |
| Apagar a foto ao excluir a viagem | Evita arquivos órfãos acumulando no armazenamento do aparelho |

---

## Histórico de Desenvolvimento

O projeto foi construído em etapas, cada uma com seus próprios commits no GitHub.

| Etapa | O que foi feito |
| --- | --- |
| 1. Base | Criação do projeto, Model, DAO, layouts e telas de lista e cadastro |
| 2. CRUD | Edição, exclusão por menu de contexto e validação dos campos |
| 3. Câmera | Layout da foto, configuração do `FileProvider` e captura com salvamento do caminho |
| 4. GPS | Permissões de localização, botão de captura e exibição das coordenadas |
| 5. Visual | Paleta de cores, cabeçalho, campos arredondados, rolagem e mensagens (`Toast`) |
| 6. Lista | Indicação de foto e GPS em cada item e correção da rotação da foto |
| 7. Mapa | Biblioteca osmdroid, permissão de internet, tela do mapa e botão de acesso |
| 8. Acabamento | Compartilhamento da viagem, remoção da foto ao excluir, ícone próprio e capturas de tela no README |

---

## Limitações Conhecidas

- **Uma foto por viagem:** tirar outra foto substitui o caminho guardado, e o arquivo antigo continua no armazenamento do app.
- **Sem confirmação antes de excluir:** o toque longo seguido de "Deletar viagem" apaga direto.
- **Link no compartilhamento:** o endereço enviado abre o OpenStreetMap no navegador de quem recebe e depende de internet.
- **GPS depende do ambiente:** a localização é pedida ao provedor GPS, então em locais fechados pode demorar ou não retornar. O texto fica em "Buscando localização..." até a posição chegar.
- **Localização não editável à mão:** a coordenada vem sempre do GPS, e não há escolha do local pelo mapa.
- **Mapa depende de internet:** sem conexão, os marcadores aparecem sobre um fundo sem as imagens do mapa.
- **Busca e filtros:** a lista não tem busca nem ordenação por outros critérios além da mais recente.
- **Migração do banco simples:** o `onUpgrade` recria a tabela, o que apagaria os dados em uma futura mudança de esquema.
- **Sem testes automatizados:** a validação foi manual, em um celular físico e em emulador.
- **Interface pensada para retrato.**

---

## Como Executar

1. Clone o repositório:

   ```
   git clone https://github.com/joaodizaro/MeuDiarioDeViagens.git
   ```

2. Abra a pasta do projeto no **Android Studio**.

3. Aguarde o **Sync** do Gradle terminar.

4. Conecte um celular com depuração USB ativada ou inicie um emulador. Em celular físico a câmera e o GPS funcionam melhor. No emulador, o GPS pode ser definido em *Extended controls > Location*.

5. Clique em **Run** e permita o acesso à localização quando o aplicativo pedir (escolha a localização **precisa**).

**Roteiro rápido de teste:**

1. Tocar em **+ Nova viagem**, preencher local e observações, tirar uma foto e capturar a localização.
2. Tentar salvar com um campo vazio e conferir o aviso no campo.
3. Salvar e ver a viagem na lista, com as indicações de GPS e foto.
4. Tocar na viagem, conferir a foto e as coordenadas, alterar um texto e atualizar.
5. Tocar em **Ver no mapa** (com internet) e conferir o marcador do local.
6. Segurar o dedo em uma viagem e escolher **Compartilhar viagem** para enviar por outro aplicativo.
7. Segurar o dedo em uma viagem de teste e escolher **Deletar viagem**.

---

## Possíveis Melhorias Futuras

- Confirmação antes de excluir uma viagem.
- Apagar o arquivo da foto antiga ao trocar a foto de uma viagem.
- Várias fotos por viagem e miniatura na lista.
- Busca por local e filtros por data.
- Abrir o mapa já focado na viagem escolhida.
- Escolher o local tocando no mapa, sem depender do GPS.
- Backup e sincronização em nuvem.
- Migrações de banco que preservem os dados entre versões.
- Layout para paisagem e tablets.

---

## Créditos

- Mapas: © [OpenStreetMap](https://www.openstreetmap.org/copyright) contributors, exibidos com a biblioteca [osmdroid](https://github.com/osmdroid/osmdroid).
- Projetos de exemplo da disciplina de Programação III (repositório do professor), usados como referência de estrutura e de estilo de código.

---

## Autor

**João Victor Neves de Souza Mateus Dizaró**

Sistemas de Informação — UEMG (Unidade Passos) · Disciplina de Programação III

[![GitHub](https://img.shields.io/badge/GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/joaodizaro)

*Projeto desenvolvido para a disciplina de Programação III.*
