# Ourense urbano

O primeiro obxectivo funcional de Bule é o autobús urbano de Ourense. A cobertura interurbana queda nunha fase posterior.

## Fonte prioritaria

A fonte a integrar primeiro é mOUbil / Concello de Ourense. A análise previa da aplicación identificou estes recursos:

- `GET /api/v1/lineas`
- `GET /api/v1/paradas`
- `GET /api/v1/festivos`

A integración aínda depende de confirmar o host da API, os mecanismos de autenticación autorizados e as condicións de reutilización. Non se gardan tokens nin valores de autenticación no repositorio. O cliente devolve os erros HTTP 401/403 sen tentar eludir a autenticación.

Avanza Ourense servirá como fonte pública adicional de contraste para liñas, percorridos, paradas, horarios e avisos.

## Regras do horario urbano

O modelo conserva por separado:

- laborables;
- venres;
- sábados;
- domingos e festivos;
- tempada alta.

Tamén conserva sentido de ida/volta e a distinción entre hora publicada de saída da cabeceira e paso por parada. Unha saída de cabeceira non se transformará nunha hora exacta de paso polas paradas intermedias.

## Estado

- [x] Modelo urbano específico.
- [x] Cliente HTTP configurable para os tres recursos coñecidos.
- [x] Tratamento explícito de erros de autenticación.
- [x] Metadatos de procedencia e data de descarga.
- [ ] Confirmar host e acceso autorizado.
- [ ] Recuperar e validar respostas reais.
- [ ] Importar liñas, paradas, festivos, percorridos e horarios.
- [ ] Contrastar coas fichas públicas de Avanza.
- [ ] Mostrar busca, detalle de liña e horarios na app.

Non se introducirán horarios de demostración como se fosen datos reais.
