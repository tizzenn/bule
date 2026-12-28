# Bule

**O transporte público, máis preto.**

Bule é unha aplicación Android de código aberto para consultar o transporte público en autobús. O desenvolvemento comeza en Ourense e Galicia; a arquitectura non debe pechar a porta a unha posible ampliación futura a outras comunidades de España.

## Obxectivos

- Consultar liñas, paradas, percorridos e horarios.
- Diferenciar servizos urbanos, metropolitanos e interurbanos.
- Distinguir días laborables, sábados, domingos, festivos e calendarios especiais cando a fonte publique esa información.
- Gardar favoritos e permitir buscar liñas e paradas.
- Preparar os datos para funcionar localmente e actualizarse sen depender dunha nova versión da aplicación.
- Manter unha aplicación lixeira, accesible, sen publicidade nin analítica.

## Criterios de fiabilidade dos datos

Bule non inventará expedicións nin horarios.

- Cada conxunto de datos deberá conservar a súa fonte, data de obtención e, cando sexa posible, período de vixencia.
- Os horarios de saída de cabeceira non se presentarán como horas exactas de paso polas paradas intermedias.
- As estimacións deberán identificarse claramente como estimacións.
- Os servizos baixo demanda e escolares distinguiranse dos servizos regulares.
- Non se presentará información como tempo real se non procede dunha fonte que ofreza tempo real.

## Fontes iniciais en estudo

- **Avanza Ourense:** información pública de liñas, paradas, percorridos, horarios e avisos.
- **Xunta de Galicia / TPGAL / Bus.gal:** información de transporte público regular por estrada e servizos interurbanos.
- **mOUbil / Concello de Ourense:** fonte potencial para datos urbanos, pendente de confirmar o acceso autorizado e as condicións de reutilización.

A integración de cada fonte estará condicionada á súa dispoñibilidade técnica e ás súas condicións de uso. Non se incluirán credenciais privadas nin se tentará eludir mecanismos de autenticación.

## Estado do proxecto

Fase inicial: definición da arquitectura, verificación das fontes de datos e preparación do colector. A aplicación Android e os datos de servizo aínda non se consideran listos para uso público.

## Desenvolvemento

O proxecto pretende empregar tecnoloxías nativas de Android, con Kotlin e Jetpack Compose. A estrutura definitiva e as decisións de implementación documentaranse a medida que se consoliden.

## Licenza

A licenza do código e as condicións de redistribución dos datos incorporados están pendentes de definir. As condicións de cada fonte de datos deberán respectarse por separado.
