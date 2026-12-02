# language: es
@HU03 @RF3
Característica: Generar el ranking de hospitales por índice de afectación
  Como funcionario del MINSA
  Quiero ver los hospitales ordenados de mayor a menor índice de afectación
  Para decidir a cuál destinar primero los recursos

  Escenario: Ordenar los hospitales de forma descendente
    Dado los siguientes hospitales con su índice de afectación
      | hospital             | indice | poblacion |
      | H. Bernales          | 41.5   | 260000    |
      | H. Loayza            | 78.3   | 320000    |
      | H. Huaycán           | 62.0   | 150000    |
    Cuando se genera el ranking
    Entonces el orden del ranking es "H. Loayza, H. Huaycán, H. Bernales"

  Escenario: Desempatar por población afectada
    Dado los siguientes hospitales con su índice de afectación
      | hospital             | indice | poblacion |
      | H. Santa Rosa        | 80.0   | 120000    |
      | H. San Juan de Lurigancho | 80.0 | 450000 |
    Cuando se genera el ranking
    Entonces el orden del ranking es "H. San Juan de Lurigancho, H. Santa Rosa"
