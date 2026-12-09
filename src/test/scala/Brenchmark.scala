import Oraculo.*
import ReconstCadenas.*
import ReconstCadenasPar.*

import scala.util.Random
import org.scalameter.*

// Ejecutar con:  sbt "Test/runMain Brenchmark"
object Brenchmark {

  val random = new Random(42) // semilla fija: mismas secuencias en cada corrida

  def secAlAzar(long: Int): Seq[Char] =
    Seq.fill(long)(alfabeto(random.nextInt(4)))

  val costoOraculo = 1
  val umbral = 16

  // Pocas repeticiones: cada llamada al oraculo duerme costoOraculo ms,
  // asi que repetir mucho hace que el benchmark tarde horas.
  val medidor = config(
    Key.exec.minWarmupRuns := 1,
    Key.exec.maxWarmupRuns := 2,
    Key.exec.benchRuns := 3,
    Key.verbose := false
  ).withWarmer(new Warmer.Default)

  def medir(codigo: => Any): Double =
    medidor.measure { codigo }.value

  // Mide solo si n <= max; si no, imprime "-" (evita correr lo que no termina)
  def celda(n: Int, max: Int)(codigo: => Any): String =
    if (n <= max) f"${medir(codigo)}%.2f" else "-"

  // Limites segun cuantas llamadas al oraculo hace cada algoritmo
  val maxIngenuo = 8     // 4^n candidatos
  val maxMejorado = 64
  val maxTurbo = 64
  val maxFiltrados = 512 // TurboMejorada y TurboAcelerada

  def main(args: Array[String]): Unit = {
    // potencias de 2, porque las versiones Turbo lo exigen
    val ns = Seq(4, 8, 16, 32, 64, 128, 256, 512)
    val secuencias = ns.map(n => (n, secAlAzar(n)))

    println("n\tIngenuo\tMejorado\tTurbo\tTurboMej\tTurboAc\t" +
      "IngenuoPar\tMejoradoPar\tTurboPar\tTurboMejPar\tTurboAcPar")

    for ((n, sec) <- secuencias) {
      val o = crearOraculo(costoOraculo)(sec)

      val fila = Seq(
        celda(n, maxIngenuo)(reconstruirCadenaIngenuo(n, o)),
        celda(n, maxMejorado)(reconstruirCadenaMejorado(n, o)),
        celda(n, maxTurbo)(reconstruirCadenaTurbo(n, o)),
        celda(n, maxFiltrados)(reconstruirCadenaTurboMejorada(n, o)),
        celda(n, maxFiltrados)(reconstruirCadenaTurboAcelerada(n, o)),
        celda(n, maxIngenuo)(reconstruirCadenaIngenuoPar(umbral)(n, o)),
        celda(n, maxMejorado)(reconstruirCadenaMejoradoPar(umbral)(n, o)),
        celda(n, maxTurbo)(reconstruirCadenaTurboPar(umbral)(n, o)),
        celda(n, maxFiltrados)(reconstruirCadenaTurboMejoradaPar(umbral)(n, o)),
        celda(n, maxFiltrados)(reconstruirCadenaTurboAceleradaPar(umbral)(n, o))
      )

      println((n.toString +: fila).mkString("\t"))
    }
  }
}