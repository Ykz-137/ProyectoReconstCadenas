==============================================================
PROYECTO: EL PROBLEMA DE LA RECONSTRUCCIÓN DE CADENAS (PRC)
Fundamentos de Programación Funcional y Concurrente (750013C)
Escuela de Ingeniería de Sistemas y Computación - Universidad del Valle
Grupo 5 - Diciembre de 2026
==============================================================

INTEGRANTES
- Joseph David Terreros López (202521011)
- Frank Leonardo Silva Castillo (202517614)
- Yoskar Alomía Alvarado (202521297)
- Carlos Andrés Meneses Llantén (202516714)

PROFESOR: Juan Francisco Díaz Frías

==============================================================
CONTENIDO DEL ARCHIVO ENTREGADO
==============================================================

Informe_del_proyecto.pdf             Informe del proyecto (descripción, corrección,
                                     pruebas, análisis de rendimiento y uso de IA)
Readme.txt                           Este archivo
build.sbt                            Configuración de sbt y dependencias
project/build.properties             Versión de sbt (1.10.7)
src/main/scala/
  common/package.scala               Utilidades de paralelismo de tareas (provisto)
  Oraculo/package.scala              alfabeto, tipo Oraculo y crearOraculo (provisto)
  ArbolSufijos/package.scala         Trie (Nodo/Hoja) y funciones pertenece,
                                     adicionar y arbolDeSufijos
  ReconstCadenas/package.scala       Versiones secuenciales: reconstruirCadenaIngenuo,
                                     Mejorado, Turbo, TurboMejorada y TurboAcelerada
  ReconstCadenasPar/package.scala    Versiones paralelas (reciben `umbral`):
                                     IngenuoPar, MejoradoPar, TurboPar,
                                     TurboMejoradaPar y TurboAceleradaPar
src/test/scala/
  Pruebas.sc                         Script de ejemplo del enunciado; al inicio se le
                                     agregaron los casos de IA de §5.3 (gt, aaaa y
                                     acac sobre las diez versiones). No es nuestra
                                     suite: no verifica con contadores, solo imprime
  PruebasFuncionales.scala           Suite funcional del grupo: compara por igualdad
                                     las 10 versiones contra la cadena original
  Brenchmark.scala                   Medición de tiempos secuencial vs. paralelo con
                                     org.scalameter (genera las tablas del informe)

Los cinco paquetes (ArbolSufijos, ReconstCadenas, ReconstCadenasPar, common y
Oraculo) corren en conjunto, dentro de la estructura src/main/scala de IntelliJ.

==============================================================
REQUISITOS
==============================================================

- JDK 17 o superior (las mediciones del informe se hicieron con Temurin JDK 21)
- sbt 1.10.x
- Scala 3.10.1 (la descarga sbt automáticamente según build.sbt)
- Dependencias (las resuelve sbt): scala-parallel-collections 1.2.0 y
  scalameter-core 0.21 (solo para pruebas y benchmarks)

==============================================================
INSTRUCCIONES DE EJECUCIÓN
==============================================================

Todos los comandos se ejecutan desde la carpeta raíz del proyecto (donde está
build.sbt).

1. COMPILAR

   $ sbt clean compile

2. PRUEBAS FUNCIONALES (suite del grupo)

   $ sbt "Test/runMain PruebasFuncionales"

   Prueba 6 formas de cadena (n = 1, n = 2, un solo símbolo, periódica, símbolo
   distinto al final, aleatoria con semilla fija) y los tamaños 4, 8, ..., 256
   sobre las 10 versiones. Cada línea imprime OK, falla, o "no se prueba" cuando
   la función tiene tope de tamaño o exige n potencia de 2. Dura menos de un minuto.

   Para incluir también 512 y 1024 (la corrida completa tarda unos 8 minutos):

   $ sbt "Test/runMain PruebasFuncionales completo"

3. SCRIPT DEL ENUNCIADO (Pruebas.sc)

   Abrirlo en IntelliJ (src/test/scala/Pruebas.sc) y ejecutarlo como worksheet.
   Arriba están los tres casos de IA de §5.3; después vienen las pruebas del
   enunciado, con tamaños de hasta 4096, por lo que puede tardar mucho.

4. BENCHMARK (tiempos y aceleración)

   $ sbt "Test/runMain Brenchmark [costoOraculoMs] [umbral] [n1 n2 ...]"

   - costoOraculoMs: milisegundos de espera por consulta al oráculo (defecto 0)
   - umbral: tamaño de SC a partir del cual las versiones paralelas usan
     paralelismo (defecto 64)
   - n1 n2 ...: tamaños a medir (defecto 4, 8, 16, ..., 1024)

   Ejemplos:

   $ sbt "Test/runMain Brenchmark"                    (todos los tamaños, ~25 min)
   $ sbt "Test/runMain Brenchmark 0 64 4 8 16 32 64 128 256"   (tabla 4.3.1, ~1 min)
   $ sbt "Test/runMain Brenchmark 0 64 512"           (fila de 512, ~2 min)
   $ sbt "Test/runMain Brenchmark 0 64 1024"          (fila de 1024, ~20 min)
   $ sbt "Test/runMain Brenchmark 1 64 16 32 64"      (oráculo con costo de 1 ms)

   También existe el alias `sbt bench`, equivalente a "Test/runMain Brenchmark".

   La salida es una tabla con n, algoritmo, tiempo secuencial (ms), tiempo
   paralelo (ms) y aceleración (secuencial / paralelo). La JVM de pruebas arranca
   con -Xmx4g (definido en build.sbt). El Ingenuo en n = 12 necesita unos 8 GB de
   heap; con -Xmx4g esa celda se reporta como no medida en lugar de abortar.

==============================================================
USO DE LAS FUNCIONES DESDE UN SCRIPT O LA CONSOLA
==============================================================

   import Oraculo._
   import ReconstCadenas._
   import ReconstCadenasPar._

   val sec = Seq('g','a','a','t','c','c','a','g')
   val o   = crearOraculo(1)(sec)                  // oráculo con costo de 1 ms

   reconstruirCadenaTurboAcelerada(sec.length, o)  // versión secuencial
   reconstruirCadenaTurboAceleradaPar(64)(sec.length, o)  // versión paralela, umbral 64

==============================================================
NOTAS IMPORTANTES
==============================================================

- Las versiones Turbo, TurboMejorada y TurboAcelerada (secuenciales y paralelas)
  requieren que n sea potencia de 2 mayor que 1 (2, 4, 8, ...). Con n = 1 no
  terminan.
- El Ingenuo genera las 4^n cadenas candidatas en memoria, por lo que se prueba
  hasta n = 12 (n = 12 requiere un heap de unos 8 GB).
- Las versiones paralelas combinan paralelismo de datos (colecciones paralelas
  .par con scala-parallel-collections) y, en TurboMejoradaPar, paralelismo de
  tareas (parallel del paquete common). El umbral controla cuándo se paraleliza.
- El costo del oráculo es configurable. Las tablas del informe se midieron con
  costo 0 para aislar el efecto de la paralelización sobre el algoritmo.
- Las funciones de reconstrucción son puras y usan estructuras inmutables; el
  uso de .head/.get en los casos base se justifica porque el problema garantiza
  que la cadena existe (ver informe). Los programas de prueba y benchmark usan
  println y Random, por lo que no son puros.

