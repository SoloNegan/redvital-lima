# language: es
@HU02 @RF2
Característica: Calcular el índice de afectación de un hospital
  Como funcionario de la DIRIS
  Quiero que el sistema calcule un índice de afectación de 0 a 100 para cada obra
  Para saber con datos objetivos qué tan grave es la situación de cada hospital

  # Los decimales se escriben con coma porque el archivo está en español (# language: es).
  Esquema del escenario: Cálculo del índice con la fórmula ponderada
    Dado una obra con <retraso> días de retraso, <desviacion> puntos de desviación presupuestal y <tramite> días en trámite
    Y la obra se encuentra en la etapa "<etapa>" con estado paralizada "<paralizada>"
    Cuando el sistema calcula el índice de afectación
    Entonces el índice obtenido es <indice>
    Y el semáforo del hospital es "<semaforo>"

    Ejemplos:
      | retraso | desviacion | tramite | etapa                   | paralizada | indice | semaforo |
      | 167     | 23,11      | 120     | ADENDA                  | si         | 78,3   | ROJO     |
      | 90      | 20         | 45      | ASIGNACION_PRESUPUESTAL | no         | 44,0   | NARANJA  |
      | 0       | 0          | 0       | EJECUCION               | no         | 3,0    | VERDE    |

  Escenario: El índice nunca supera 100
    Dado una obra con 500 días de retraso, 300 puntos de desviación presupuestal y 400 días en trámite
    Y la obra se encuentra en la etapa "ADENDA" con estado paralizada "si"
    Cuando el sistema calcula el índice de afectación
    Entonces el índice obtenido es 100,0
