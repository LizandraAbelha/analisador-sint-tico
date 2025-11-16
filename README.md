# README - Analisador Sintático de Perguntas e Respostas com Geração de URL

**Autor:** Lizandra Abelha

##  Descrição

Este projeto implementa um analisador sintático simples em Java que processa perguntas e respostas relacionadas a documentos. 

Ele classifica os tokens das frases, identifica a estrutura da pergunta ou resposta, e gera URLs de busca baseadas na consulta extraída.

As perguntas e respostas válidas devem seguir a gramática definida no arquivo de especificação (atividade 2A), com formatos, títulos, autores, datas e tamanhos reconhecidos.

## Como Usar

### Pré-requisitos
- Java 8 ou superior instalado

### Instalação e Execução

1. **Extraia o conteúdo** do arquivo `atividade2b.zip` para uma pasta qualquer

2. **Abra o terminal ou prompt de comando** e navegue até a pasta dos arquivos:
   ```bash
   cd caminho/para/a/pasta/atividade2b
   ```

3. **Configure o encoding** (apenas Windows):
   ```bash
   chcp 65001
   ```

4. **Compile os arquivos Java**:
   ```bash
   javac *.java
   ```

5. **Execute o programa principal**:
   ```bash
   java atividade2b.Main
   ```

6. **Digite uma pergunta ou resposta** seguindo a gramática abaixo
   
7. **Para sair**, digite `sair`

##  Gramática das Perguntas e Respostas Suportadas

###  Perguntas

- `Qual documento está no <formato>?`
- `Que tamanho tem <formato>?`
- `Qual documento tem o título <titulo>?`
- `Qual documento foi criado em <data>?`
- `Quem escreveu o documento com título <titulo>?`

###  Respostas

- `O formato é <formato>.`
- `Quero tamanho maior que <numero>.`
- `O título é <titulo>.`
- `O documento foi criado em <data>.`
- `O autor é <autor>.`

###  Definições

- **`<formato>`**: PDF, DOCX, TXT, HTML, PPTX ou CSV
- **`<titulo>`** e **`<autor>`**: texto livre entre aspas (ex: `"Dom Casmurro"`)
- **`<data>`**: formato `dd/mm/aaaa` (ex: `15/07/2023`)
- **`<numero>`**: números inteiros

##  Funcionamento

- O programa analisa a frase digitada, classifica seus tokens e identifica se é pergunta ou resposta
- Verifica se a estrutura está completa conforme a gramática definida
- Caso a pergunta esteja incompleta, o sistema pede a complementação
- Quando a consulta está completa, o programa gera três URLs de busca para pesquisa na base de dados simulada

##  Exemplo de Uso

**Entrada:**
```
qual o autor do livro "Dom Casmurro"?
```

**Saída:**
- Tokens classificados
- Confirma pergunta reconhecida
- URLs geradas para pesquisa

##  Agradecimentos

Obrigado por usar o Analisador Sintático!
