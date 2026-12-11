import common._
import scala.collection.parallel.CollectionConverters._
import Oraculo._
import ArbolSufijos._

package object ReconstCadenasPar {
  // Ahora versiones paralelas

  def reconstruirCadenaIngenuoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa paralelismo de tareas
    def generar(k: Int): Seq[Seq[Char]] = k match {
      case 0 => Seq(Seq())
      case _ => for {
        s <- generar(k - 1)
        c <- alfabeto
      } yield s :+ c
    }

    val todas = generar(n)
    if (todas.length > umbral) todas.par.find(o).get
    else todas.find(o).get
  }

  def reconstruirCadenaMejoradoPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa paralelismo de tareas y/o datos
    def iterar(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      val filtrados =
        if (sc.length > umbral) {
          (for {
            s <- sc
            c <- alfabeto
          } yield s :+ c).par.filter(o).seq
        } else {
          for {
            s <- sc
            c <- alfabeto
            w = s :+ c
            if o(w)
          } yield w
        }
      if (k == n) filtrados.head
      else iterar(k + 1, filtrados)
    }

    iterar(1, Seq(Seq()))
  }

  def reconstruirCadenaTurboPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa paralelismo de tareas y/o datos
    def iterar(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      val candidatos = for {
        s1 <- sc
        s2 <- sc
      } yield s1 ++ s2
      val validos =
        if (candidatos.length > umbral) candidatos.par.filter(o).seq
        else candidatos.filter(o)
      if (k == n) validos.head
      else iterar(k * 2, validos)
    }

    iterar(2, alfabeto.map(Seq(_)))
  }

  def reconstruirCadenaTurboMejoradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa paralelismo de tareas y/o datos
    def subcadenas(s: Seq[Char], k: Int): Seq[Seq[Char]] =
      (0 to s.length - k).map(i => s.slice(i, i + k))

    def filtrarPar(sc: Seq[Seq[Char]], k: Int): Seq[Seq[Char]] = {
      val conjunto = sc.toSet
      val (mitad1, mitad2) = sc.splitAt(sc.length / 2)
      val (f1, f2) = parallel(
        for {
          s1 <- mitad1
          s2 <- sc
          w = s1 ++ s2
          if (0 to w.length - k).forall(i => conjunto(w.slice(i, i + k)))
        } yield w,
        for {
          s1 <- mitad2
          s2 <- sc
          w = s1 ++ s2
          if (0 to w.length - k).forall(i => conjunto(w.slice(i, i + k)))
        } yield w
      )
      f1 ++ f2
    }

    def filtrarSeq(sc: Seq[Seq[Char]], k: Int): Seq[Seq[Char]] = {
      val conjunto = sc.toSet
      for {
        s1 <- sc
        s2 <- sc
        w = s1 ++ s2
        if (0 to w.length - k).forall(i => conjunto(w.slice(i, i + k)))
      } yield w
    }

    def iterar(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      val candidatos =
        if (sc.length > umbral) filtrarPar(sc, k / 2)
        else filtrarSeq(sc, k / 2)
      val validos =
        if (candidatos.length > umbral) candidatos.par.filter(o).seq
        else candidatos.filter(o)
      if (k == n) validos.head
      else iterar(k * 2, validos)
    }

    iterar(2, alfabeto.map(Seq(_)))
  }


  def reconstruirCadenaTurboAceleradaPar(umbral: Int)(n: Int, o: Oraculo): Seq[Char] = {
    // recibe la longitud de la secuencia que hay que reconstruir (n, potencia de 2), y un oraculo para esa secuencia
    // y devuelve la secuencia reconstruida
    // Usa la propiedad de que si s=s1++s2 entonces s1 y s2 tambien son subsecuencias de s
    // Usa arboles de sufijos para guardar Seq[Seq[Char]]
    // Usa paralelismo de tareas y/o datos
    def subcadenas(s: Seq[Char], k: Int): Seq[Seq[Char]] =
      (0 to s.length - k).map(i => s.slice(i, i + k))

    def filtrar(trie: Trie, sc: Seq[Seq[Char]], k: Int): Seq[Seq[Char]] =
      for {
        s1 <- sc
        s2 <- sc
        w = s1 ++ s2
        if (0 to w.length - k).forall(i => pertenece(w.slice(i, i + k), trie))
      } yield w

    def iterar(k: Int, sc: Seq[Seq[Char]]): Seq[Char] = {
      val trie = arbolDeSufijos(sc)
      val candidatos = filtrar(trie, sc, k / 2)
      val validos =
        if (candidatos.length > umbral) candidatos.par.filter(o).seq
        else candidatos.filter(o)
      if (k == n) validos.head
      else iterar(k * 2, validos)
    }

    iterar(2, alfabeto.map(Seq(_)))
  }
}