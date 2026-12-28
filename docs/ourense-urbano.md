# Ourense urbano

O primeiro obxectivo funcional de Bule é o autobús urbano de Ourense. A cobertura interurbana queda nunha fase posterior.

## Fonte pública principal: Avanza Ourense

A fonte inicial de datos é a web oficial de [Avanza Ourense](https://ourense.avanzagrupo.com/gl/inicio), que publica o catálogo de liñas e fichas individuais con percorridos, paradas, horarios por tipo de día e avisos.

O catálogo incorporado en `app/src/main/assets/ourense/urban-lines.json` contén as 16 liñas que aparecen na páxina oficial consultada o 28-12-2026. Este primeiro ficheiro é só un catálogo de identificación: non inclúe aínda paradas nin expedicións horarias.

Cada ficha de liña debe extraerse e validarse individualmente. Os avisos teñen prioridade sobre a ficha estática cando modifican temporalmente un percorrido, unha parada ou un horario.

## Fonte secundaria: mOUbil / Concello de Ourense

A análise previa da aplicación identificou estes recursos:

- `GET /api/v1/lineas`
- `GET /api/v1/paradas`
- `GET /api/v1/festivos`

A integración depende de confirmar o host da API, os mecanismos de autenticación autorizados e as condicións de reutilización. Non se gardan tokens nin valores de autenticación no repositorio. O cliente devolve os erros HTTP 401/403 sen tentar eludir a autenticación.

mOUbil empregarase como contraste e posible fonte complementaria cando se confirme o acceso autorizado.

## Regras do horario urbano

O modelo conserva por separado:

- laborables;
- venres, cando a fonte os distinga;
- sábados;
- domingos e festivos;
- tempada alta ou calendarios especiais, cando estean publicados.

Tamén conserva sentido de ida/volta e a distinción entre hora publicada de saída da cabeceira e paso por parada. Unha saída de cabeceira non se transformará nunha hora exacta de paso polas paradas intermedias.

## Estado

- [x] Modelo urbano específico.
- [x] Cliente HTTP configurable para os tres recursos coñecidos de mOUbil.
- [x] Catálogo oficial inicial das 16 liñas de Avanza.
- [x] Lectura do catálogo JSON na pantalla inicial.
- [x] Tratamento explícito de erros de autenticación mOUbil.
- [ ] Revisar e documentar as condicións de reutilización dos datos de Avanza.
- [ ] Importar e validar as paradas e os dous sentidos de cada liña.
- [ ] Importar expedicións por tipo de día e calendario.
- [ ] Incorporar avisos e resolver cambios temporais.
- [ ] Contrastar os datos co Concello/mOUbil.
- [ ] Desenvolver detalle de liña, mapa, busca de paradas e horarios.

Non se introducirán horarios de demostración como se fosen datos reais. O catálogo actual non debe interpretarse como unha base de datos de servizo completa.
