# language: es
@HU04 @RF4
Característica: Recibir alertas de obras críticas
  Como funcionario de la DIRIS
  Quiero recibir una alerta cuando una obra se paraliza o supera el retraso permitido
  Para actuar antes de que la situación del hospital empeore

  Escenario: Se paraliza una obra en ejecución
    Dado una obra en ejecución con 10 días de retraso y 45 % de avance físico
    Cuando el estado de la obra cambia a "PARALIZADA"
    Entonces se genera una alerta pendiente de tipo "PARALIZACION"
    Y se notifica al funcionario

  Escenario: La obra supera el retraso permitido
    Dado una obra en ejecución con 45 días de retraso y 45 % de avance físico
    Cuando se registra un nuevo avance de la obra
    Entonces se genera una alerta pendiente de tipo "VENCIMIENTO"

  Escenario: Una obra al día no genera alertas
    Dado una obra en ejecución con 5 días de retraso y 45 % de avance físico
    Cuando se registra un nuevo avance de la obra
    Entonces no se genera ninguna alerta
