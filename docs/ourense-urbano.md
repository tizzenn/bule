# Ourense urbano

O primeiro obxectivo funcional de Bule é o autobús urbano de Ourense. A cobertura interurbana queda nunha fase posterior.

## Fonte pública principal: Avanza Ourense

A fonte inicial de datos é a web oficial de [Avanza Ourense](https://servicios-especiales.avanzagrupo.com/ourense), que publica o catálogo de liñas e fichas individuais con percorridos, paradas, horarios por tipo de día e avisos.

O catálogo incorporado en `app/src/main/assets/ourense/urban-lines.json` reproduce as 16 entradas visibles na páxina pública consultada o 28-12-2026. Este catálogo identifica liñas, pero non representa por si só unha cobertura completa validada.

### Discrepancia pendente sobre o número de liñas

A páxina actual de liñas e horarios indica 16 liñas: 1–13, 14A, 14B e 16. Porén, o centro de axuda oficial, actualizado o 21-07-2026, afirma que hai 18 liñas: 16 diúrnas (1–13 e 15–16) máis as dúas nocturnas 14A e 14B. Esa descrición implica unha liña 15 que non aparece no selector actual.

Non se engade unha liña 15 nin se elimina ningunha entrada ata aclarar a discrepancia con Avanza ou cunha fonte municipal actualizada.

## Percorridos importados

O ficheiro `app/src/main/assets/ourense/urban-routes.json` contén 15 liñas con percorridos de ida e volta e, ademais, as 32 expedicións laborables da L12. A L12 non se representa como unha ruta lineal porque a súa ficha publica patróns de servizo diferentes:

| Liña | Ida | Volta | Tipo |
|---|---:|---:|---|
| L1 | 21 | 20 | Diúrna |
| L2 | 22 | 21 | Diúrna |
| L3 | 51 | 51 | Diúrna · aviso municipal engade parada que non figura na lista dinámica |
| L4 | 33 | 35 | Diúrna |
| L5 | 37 | 35 | Diúrna · desvío por obras publicado |
| L6 | 39 | 33 | Diúrna |
| L7 | 29 | 29 | Diúrna |
| L8 | 22 | 19 | Diúrna |
| L9 | 33 | 31 | Diúrna |
| L10 | 29 | 26 | Diúrna |
| L11 | 41 | 39 | Diúrna |
| L12 | — | — | 32 expedicións laborables · patróns variables |
| L13 | 63 | 64 | Diúrna |
| L14A | 22 | 20 | Nocturna · Moucho Bus |
| L14B | 19 | 18 | Nocturna · Moucho Bus |
| L16 | 30 | 31 | Diúrna |

As secuencias proceden das fichas dinámicas oficiais de Avanza consultadas o 28-12-2026, complementadas para a L3 co aviso municipal do 25-05-2026 que amplía o percorrido pola Rúa da Rábeda ata o Hotel Auriense. A L3 incorpora tamén os horarios por tipo de día do folleto oficial (32 saídas por sentido en laborables, 19 en sábados e 12 en domingos/festivos). A ficha dinámica oficial consultada o 28-12-2026 lista 50 paradas por sentido, pero non inclúe Rúa da Rábeda s/n. O aviso municipal do 25-05-2026 confirma expresamente esa nova parada en ambos sentidos; Bule conserva esa parada adicional e, polo tanto, modela 51 elementos por sentido. A discrepancia queda documentada e require aclaración con Avanza. A saída laborable das 22:10 só chega ata Xardín do Posío. Non hai coordenadas nin tempos de paso por parada neste conxunto de datos. Para a L12 incorpóranse as 32 saídas laborables e a descrición do seu patrón; non se presenta como un itinerario continuo nin se extrapolan horarios a sábados, domingos ou festivos.

As liñas 14A e 14B son servizos nocturnos Moucho Bus e non deben tratarse como liñas diúrnas. A ficha da L5 mostraba un aviso de desvío por obras na estrada do Seminario cando se consultou: a secuencia importada reflicte ese itinerario publicado e debe revisarse antes de presentala como percorrido normal. A ficha dinámica actual da liña 3 publica 50 paradas por sentido, pero non inclúe Rúa da Rábeda s/n. O modelo conserva esa parada adicional por estar confirmada no aviso municipal, e exclúe Alto do Cumial (Panadería) e Cumial (Mesón), tamén anuladas nese aviso. A L12 está modelada como expedicións e patróns separados, non como unha única ruta lineal.

As fichas poden cambiar por avisos e desvíos temporais. A L12 tiña un aviso de desvíos para o 31-12-2026 na consulta do 28-12-2026. A aplicación oculta automaticamente este aviso a partir do 01-01-2027 mediante a súa data de caducidade. Antes de publicar unha versión estable hai que volver contrastar cada secuencia e documentar os avisos activos.

## Horarios

A L2 incorpora as saídas completas de laborables, sábados e domingos/festivos do folleto oficial de Avanza publicado en abril de 2026. A L3 incorpora as saídas do folleto específico da liña, incluíndo os tres tipos de día; a ficha dinámica actual confirma 32 saídas laborables por sentido e ofrece selección de laborables, sábados e domingos/festivos. A ficha dinámica actual confirma tres tipos de día e 32 saídas laborables por sentido. O folleto oficial descargable contén os horarios completos importados; a saída parcial das 22:10 debe manterse identificada como tal. A L12 incorpora as 32 expedicións laborables publicadas coa súa descrición de patrón. As horas da L2 son saídas nas cabeceiras; as da L12 identifican expedicións e patróns. Ningunha delas representa tempos exactos de paso polas paradas intermedias. Non se incorporan aínda os horarios completos das outras liñas. Algúns PDF descargables dispoñibles teñen unha data de publicación anterior e non se consideran suficientes para afirmar que o calendario completo segue vixente.

O modelo conserva por separado laborables, sábados e domingos/festivos, así como a dirección asociada a cada saída. Cómpre revisar o folleto de abril de 2026 fronte ás fichas dinámicas antes dunha publicación estable e actualizar os datos cando Avanza modifique os calendarios.

## Investigación GTFS e consultas por parada (28-12-2026)

A documentación técnica de [APIs Transporte Público Galicia](https://tpgalicia.codeberg.page/urban/ourense/) identifica estas fontes:

### GTFS estático

- Feed publicado por Avanza: [gtfs-urbano-ourense.zip](https://ourense.avanzagrupo.com/gt/gtfs-urbano-ourense.zip).
- Alternativa no NAP estatal: [dataset 1387](https://nap.transportes.gob.es/Files/Detail/1387).
- **Non importar directamente como fonte de horarios:** a documentación técnica consultada cualifica os GTFS de Ourense como completamente desactualizados, con liñas antigas e horarios incorrectos para determinados servizos (nocturnos e especiais). O feed só se poderá usar como material auxiliar para comparar identificadores, xeometrías e estrutura, tras validar cada rexistro fronte ás fichas oficiais actuais.

### Estimacións individualizadas por parada

Non se localizou un feed público GTFS-Realtime nin SIRI de Ourense. A documentación técnica describe, en cambio, unha consulta web por identificador de parada:

- Endpoint documentado na versión máis recente da guía: `GET https://consultasqrou.avanzagrupo.com/default.aspx/?parada={ID}`.
- Resposta HTML; as filas de tres celas da táboa `#GridView1` conteñen liña, ruta e minutos restantes.
- Unha guía anterior documenta tamén `https://estimaciones.avanzagrupo.com/qr.aspx/?stop={ID}`; non se asume que ambos endpoints sigan activos ou sexan equivalentes.
- Os identificadores deben obterse dos QR físicos das paradas ou dunha fonte municipal verificable. O exemplo `45` da documentación é ilustrativo, non unha identificación confirmada para unha parada da L3.

Isto podería permitir mostrar minutos estimados para unha parada concreta, pero non proporciona por si só horarios teóricos completos por parada nin posicións GPS dos autobuses. Antes de integrar cómpre comprobar a resposta real, a estabilidade do endpoint, o mapeo de IDs a paradas da L3, as políticas de acceso/reutilización e o comportamento cando non hai servizo ou falla a consulta. Non se gardarán estimacións en caché como se fosen horarios oficiais.

Tamén se documenta a consulta de avisos en `https://ourense.avanzagrupo.com/avisos`; a guía describe extracción do HTML das seccións de aviso. Debe validarse antes de automatizar a súa importación.

### Decisión para Bule

- Manter os horarios oficiais de cabeceira xa transcritos como fonte separada e etiquetada.
- Non utilizar o GTFS antigo para sobrescribir percorridos nin horarios actuais.
- Investigar os QR da L3 para obter os IDs reais e probar a consulta individualizada.
- Só mostrar minutos restantes como estimación de chegada, con hora de consulta e estado de dispoñibilidade; nunca como paso horario programado.
- Non implementar un falso servizo en tempo real se a consulta non se pode verificar.

## Fonte secundaria: mOUbil / Concello de Ourense

A análise previa da aplicación identificou estes recursos:

- `GET /api/v1/lineas`
- `GET /api/v1/paradas`
- `GET /api/v1/festivos`

A integración depende de confirmar o host da API, os mecanismos de autenticación autorizados e as condicións de reutilización. Non se gardan tokens nin valores de autenticación no repositorio. O cliente devolve os erros HTTP 401/403 sen tentar eludir a autenticación.

mOUbil empregarase como contraste e posible fonte complementaria cando se confirme o acceso autorizado.

## Estado

- [x] Modelo urbano específico e cliente HTTP configurable para mOUbil.
- [x] Catálogo das 16 entradas visibles na páxina actual de Avanza.
- [x] Discrepancia entre o catálogo web e o centro de axuda documentada.
- [x] Percorridos de ida e volta importados para as liñas 1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11, 13, 14A, 14B e 16.
- [x] Pantalla de detalle con orde de paradas para todas as liñas importadas.
- [x] 32 expedicións laborables da L12 con patróns separados e sen inventar unha ruta única.
- [ ] Revisar e documentar as condicións de reutilización dos datos de Avanza.
- [ ] Contrastar os percorridos importados cos avisos e co Concello/mOUbil.
- [ ] Resolver coa operadora a discrepancia L3: a ficha dinámica lista 50 paradas por sentido, pero o aviso municipal engade Rúa da Rábeda s/n en ambos sentidos (51 elementos no modelo).
- [ ] Completar o calendario da L12 para sábados, domingos e festivos e contrastar a validez dos patróns.
- [ ] Aclarar se existe a liña 15 e obter o seu percorrido se corresponde.
- [x] Importar horarios da L2 por tipo de día desde o folleto oficial de abril de 2026; pendente de nova validación antes dunha versión estable.
- [x] Importar horarios da L3 por tipo de día e incorporar as 50 paradas listadas na ficha dinámica e a parada Rúa da Rábeda s/n do aviso municipal (51 elementos por sentido; discrepancia pendente); revisar a vixencia do folleto antes dunha versión estable.
- [ ] Importar expedicións completas e actuais das outras liñas por tipo de día.
- [ ] Incorporar avisos e resolver cambios temporais.
- [ ] Engadir coordenadas, mapa, busca de paradas e planificación de viaxes.

Non se introducirán horarios de demostración como se fosen datos reais.
