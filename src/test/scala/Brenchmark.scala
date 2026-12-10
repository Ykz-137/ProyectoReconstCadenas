import Oraculo.*
import ReconstCadenas.*
import ReconstCadenasPar.*

import scala.util.Random
import org.scalameter.*

// Ejecutar con:  sbt "Test/runMain Brenchmark [costoOraculoMs umbral n1 n2 ...]"
//   costoOraculoMs: ms de espera por cada consulta al oraculo (defecto 0)
//   umbral: cantidad a partir de la cual las versiones paralelas usan .par (defecto 64)
//   n1 n2 ...: tamanos a medir (defecto potencias de 2 hasta 1024)
//
// Nota sobre el heap, el ingenuo materializa las 4^n cadenas, asi que n=12 pide 8 GB de ram mas o menos.
// El JVM de pruebas arranca con -Xmx4g (build.sbt) y con ese heap la celda de n=12 sale como OOM
// y el benchmark continua; para medirla hay que correr con un heap mayor.
object Brenchmark {

  // Semilla fija por tamaño: la misma cadena en cada corrida, aunque midas un n suelto
  def secAlAzar(long: Int): Seq[Char] = {
    val r = new Random(42 + long)
    Seq.fill(long)(alfabeto(r.nextInt(4)))
  }

  // Topes que medi en mi pc (no intente 2048 ni 4096, no da el pc)
  val maxIngenuo = 12 // 4^n candidatos
  val maxResto = 1024

  def esPotenciaDe2(n: Int): Boolean = n > 0 && (n & (n - 1)) == 0

  // El ingenuo en n=12 abarca 4^12 secuencias: con menos de 8 GB el JVM se queda sin memoria
  val heapMb = Runtime.getRuntime.maxMemory() / (1024 * 1024)
  def faltaHeap(nombre: String, n: Int): Boolean =
    nombre == "Ingenuo" && n >= 12 && heapMb < 7000

  // En tamaños grandes cada pasada dura minutos: un calentamiento y una medicion, porque repetir
  // 3 veces serian horas y medir en frio le carga la compilacion JIT al primer algoritmo medido
  def medidorPara(n: Int) =
    if (n >= 512)
      config(
        Key.exec.minWarmupRuns := 1,
        Key.exec.maxWarmupRuns := 1,
        Key.exec.benchRuns := 1,
        Key.verbose := false
      ).withWarmer(new Warmer.Default)
    else
      config(
        Key.exec.minWarmupRuns := 1,
        Key.exec.maxWarmupRuns := 2,
        Key.exec.benchRuns := 3,
        Key.verbose := false
      ).withWarmer(new Warmer.Default)

  // Devuelve none si la medicion no cabe en el heap, para que una celda perdida no dañe la tabla
  def medir(n: Int, codigo: => Any): Option[Double] =
    try Some(medidorPara(n).measure { codigo }.value)
    catch {
      case _: OutOfMemoryError => System.gc(); None
      case e: java.util.concurrent.ExecutionException
        if e.getCause.isInstanceOf[OutOfMemoryError] => System.gc(); None
    }

  // Una fila de la tabla: n, algoritmo, tiempo secuencial, tiempo paralelo y aceleracion
  def fila(n: Int, nombre: String, max: Int, pot2: Boolean,
           fSec: => Any, fPar: => Any): String = {
    val motivo: Option[String] =
      if (n > max) Some(s"! supera tope $max")
      else if (pot2 && !esPotenciaDe2(n)) Some("! n no es potencia de 2")
      else if (faltaHeap(nombre, n)) Some("! Necesita 8 GB aprox de heap")
      else None

    val tSec: Option[Double] = if (motivo.isEmpty) medir(n, fSec) else None
    val tPar: Option[Double] = if (motivo.isEmpty) medir(n, fPar) else None

    def texto(t: Option[Double]): String = t match {
      case Some(v) => f"$v%.2f"
      case None    => motivo.fold("- (OOM)")(m => s"- ($m)")
    }

    val aceleracion = (tSec, tPar) match {
      case (Some(s), Some(p)) if p > 0 && s > 0 => f"${s / p}%.2f"
      case _                                    => "-"
    }

    f"$n%5d  $nombre%-16s ${texto(tSec)}%14s ${texto(tPar)}%14s $aceleracion%10s"
  }

  def main(args: Array[String]): Unit = {
    val costoOraculo = if (args.length > 0) args(0).toInt else 0
    val umbral = if (args.length > 1) args(1).toInt else 64
    val ns =
      if (args.length > 2) args.drop(2).map(_.toInt).toSeq
      else Seq(4, 8, 16, 32, 64, 128, 256, 512, 1024)

    println(s"Heap maximo de la JVM: $heapMb MB")
    println(s"costoOraculo=$costoOraculo ms  umbral=$umbral  " +
      "repeticiones: 1 calentamiento + 3 hasta n=256, 1 sola desde n=512")
    println()

    println(f"${"n"}%5s  ${"algoritmo"}%-16s ${"tSec(ms)"}%14s ${"tPar(ms)"}%14s ${"aceleracion"}%10s")

    for (n <- ns) {
      // La MISMA secuencia y el MISMO oraculo para secuencial y paralelo
      val sec = secAlAzar(n)
      val o = crearOraculo(costoOraculo)(sec)

      val casos: Seq[(String, Int, Boolean, () => Any, () => Any)] = Seq(
        ("Ingenuo", maxIngenuo, false,
          () => reconstruirCadenaIngenuo(n, o),
          () => reconstruirCadenaIngenuoPar(umbral)(n, o)),
        ("Mejorado", maxResto, false,
          () => reconstruirCadenaMejorado(n, o),
          () => reconstruirCadenaMejoradoPar(umbral)(n, o)),
        ("Turbo", maxResto, true,
          () => reconstruirCadenaTurbo(n, o),
          () => reconstruirCadenaTurboPar(umbral)(n, o)),
        ("TurboMejorada", maxResto, true,
          () => reconstruirCadenaTurboMejorada(n, o),
          () => reconstruirCadenaTurboMejoradaPar(umbral)(n, o)),
        ("TurboAcelerada", maxResto, true,
          () => reconstruirCadenaTurboAcelerada(n, o),
          () => reconstruirCadenaTurboAceleradaPar(umbral)(n, o))
      )

      for ((nombre, max, pot2, fSec, fPar) <- casos)
        println(fila(n, nombre, max, pot2, fSec(), fPar()))

      println()
    }
  }
}
