# Web Scraping - Amazon Product Scraper

Este projeto realiza um **web scraping** em **Amazon Brasil** para buscar informações sobre produtos, como **descrição**, **preço à vista**, **parcelamento** e **valor total do parcelamento**. Os dados são extraídos utilizando o **Selenium** para navegar nas páginas da Amazon e, em seguida, são exportados para uma planilha **Excel** (formato `.xlsx`) usando a biblioteca **Apache POI**.

## Tecnologias Utilizadas

- **Java 17+**: Linguagem principal utilizada.
- **Spring Boot**: Framework para facilitar a configuração e inicialização do projeto.
- **Selenium WebDriver**: Utilizado para automatizar a navegação e extração de dados das páginas da Amazon.
- **Apache POI**: Usado para criar e manipular planilhas Excel.
- **Maven**: Gerenciador de dependências.

## Funcionalidades

- **Busca de Produtos**: Pesquisa de produtos por nome (ex: "Notebook") na Amazon Brasil.
- **Extração de Informações**: Extrai descrição, preço à vista, número de parcelas e valor total do parcelamento.
- **Geração de Planilha Excel**: Os dados extraídos são salvos em uma planilha Excel (`products.xlsx`).
