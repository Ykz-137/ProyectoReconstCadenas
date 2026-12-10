==============================================================
PROYECTO: RECONSTRUCCIÓN DE CADENAS (PRC)
Fundamentos de Programación Funcional y Concurrente (750013C)
Grupo 5
==============================================================

INTEGRANTES:
- Andrés Felipe Rodríguez García (202539555)
- Frank Leonardo Silva Castillo (202517614)
- Yoskar Alomía Alvarado (202521297)
- Carlos Andrés Meneses Lanten (202516714)

PROFESOR: Juan Francisco Díaz Frías

==============================================================
ESTRUCTURA DEL PROYECTO
==============================================================

src/
├── main/scala/
│   ├── common/package.scala          # Utilidades de paralelismo (provisto)
│   ├── Oraculo/package.scala         # Definición del oráculo (provisto)
│   ├── ArbolSufijos/package.scala    # Implementación de Trie y árbol de sufijos
│   ├── ReconstCadenas/package.scala  # Versiones secuenciales (5 algoritmos)
│   └── ReconstCadenasPar/package.scala # Versiones paralelas (5 algoritmos)
└── test/scala/
    ├── Pruebas.sc                    # Pruebas funcionales con println
    └── Benchmark.scala               # Mediciones de rendimiento con ScalaMeter

build.sbt                             # Configuración de SBT y dependencias

==============================================================
REQUISITOS
==============================================================

- Java JDK 11 o superior
- Scala 3.3.4 (o versión compatible)
- SBT 1.9.x o superior

==============================================================
INSTRUCCIONES DE EJECUCIÓN
==============================================================

1. PRUEBAS FUNCIONALES (verificar que funciona):

   Opción A - Worksheet de IntelliJ:
   - Abrir src/test/scala/Pruebas.sc
   - Presionar Ctrl+Shift+F10 (o botón de ejecución)
   - Verificar que todos los assert pasen sin errores

   Opción B - Consola SBT:
   $ sbt
   > test:console
   scala> :load src/test/scala/Pruebas.sc

2. BENCHMARK (medir tiempos):

   $ sbt "test:runMain Benchmark"

   Nota: El benchmark puede tardar varios minutos dependiendo del
   hardware. Los resultados se imprimen en consola en formato de
   tabla separada por tabulaciones.

3. COMPILACIÓN LIMPIA:

   $ sbt clean compile

==============================================================
DESCRIPCIÓN DE ARCHIVOS ENTREGADOS
==============================================================

1. Informe del proyecto.pdf
   Documento formal con descripción, corrección, pruebas y análisis.

2. src/main/scala/ArbolSufijos/package.scala
   Implementación del árbol de sufijos (Trie) con funciones:
   - pertenece(s, t): verifica si s está en el trie t
   - adicionar(s, t): inserta s en el trie t
   - arbolDeSufijos(ss): construye árbol de sufijos desde secuencia

3. src/main/scala/ReconstCadenas/package.scala
   Implementaciones secuenciales:
   - reconstruirCadenaIngenuo: fuerza bruta O(4^n)
   - reconstruirCadenaMejorado: incremental O(n^2) promedio
   - reconstruirCadenaTurbo: duplicación de tamaño (log n iteraciones)
   - reconstruirCadenaTurboMejorada: filtrado previo sin oráculo
   - reconstruirCadenaTurboAcelerada: usa árbol de sufijos

4. src/main/scala/ReconstCadenasPar/package.scala
   Versiones paralelas de los 5 algoritmos anteriores con parámetro
   de umbral para decidir paralelización.

5. src/test/scala/Pruebas.sc
   Casos de prueba funcionales con verificación de resultados.

6. src/test/scala/Benchmark.scala
   Medición de tiempos con org.scalameter para análisis comparativo.

==============================================================
NOTAS IMPORTANTES
==============================================================

- Los algoritmos Turbo requieren que n sea potencia de 2 (8, 16, 32...)
- El costo del oráculo está configurado en 1ms (constante pero caro)
- El umbral de paralelización puede ajustarse en Benchmark.scala
- Todas las funciones son puras e inmutables (paradigma funcional)