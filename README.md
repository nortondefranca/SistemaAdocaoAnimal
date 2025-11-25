# 🐾 Sistema de Adoção de Animais

Este é um sistema simples e funcional desenvolvido em **Java**, com foco em gerenciamento de adoção de animais.  
O objetivo é permitir o controle de animais disponíveis, adotantes, cadastro, listagem e atualização dos dados.  
O projeto foi criado utilizando o **NetBeans** e segue o padrão MVC.

---

## 🚀 Funcionalidades

- 📋 **Cadastro de Animais**
- 👨‍👩‍👧‍👦 **Cadastro de Adotantes**
- 📑 **Listagem de Animais disponíveis**
- 🔄 **Atualização de dados**
- 📂 **Organização em camadas (MVC + Repositories + Services)**

---

## 🧱 Arquitetura do Projeto

O projeto segue uma estrutura limpa e organizada:

```
/exception
/model
/repository
/service
/view
```

- **Model:** contém as entidades do sistema.  
- **Repository:** simula o acesso a dados em memória.  
- **Service:** regras de negócio.  
- **View:** interação com o usuário (CLI e/ou Swing).

---

## 🛠️ Tecnologias utilizadas

- **Java 17+**
- **NetBeans IDE 25**
- **Padrão MVC**
- **Orientação a Objetos**
- **Collections (List, Map)**

---

## ▶️ Como executar o projeto

1. Abra o NetBeans.
2. Vá em **File > Open Project**.
3. Selecione a pasta `SistemaAdocaoAnimais`.
4. Execute o arquivo principal:
   - `MainCLI.java` → interface via console  
   - ou  
   - `MainSwing.java` → interface gráfica (caso implementada)

---

## 💡 Melhorias futuras

- Persistência em banco de dados (MySQL ou PostgreSQL).
- Interface gráfica completa com Swing ou JavaFX.
- Relatórios de adoções.
- Sistema de login com níveis de acesso.
- API REST usando Spring Boot.

---

## 🤝 Contribuições

Sinta-se livre para abrir **issues**, fazer **pull requests** ou sugerir melhorias.

---

## 📄 Licença

Este projeto está licenciado sob a licença **MIT** — fique à vontade para usar como quiser.

---

## 👤 Autor

**Norton de França**  
📧 nortondefranca@gmail.com  
GitHub: [github.com/nortondefranca](https://github.com/nortondefranca)

