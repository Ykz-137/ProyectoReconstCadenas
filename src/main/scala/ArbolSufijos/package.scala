package object ArbolSufijos {
  // Definiendo otra estructura para manipular Seq[Seq[Char]]
  abstract class Trie

  case class Nodo(car: Char, marcada: Boolean,
                  hijos: List[Trie]) extends Trie

  case class Hoja(car: Char, marcada: Boolean) extends Trie

  def raiz(t: Trie): Char = t match {
    case Nodo(c, _, _) => c
    case Hoja(c, _) => c
  }


  def cabezas(t: Trie): Seq[Char] = t match {
    case Nodo(_, _, lt) => lt.map(t => raiz(t))
    case Hoja(c, _) => Seq[Char](c)
  }

  def pertenece(s: Seq[Char], t: Trie): Boolean = (s, t) match {
    // Devuelve true si la secuencia s es reconocida por el trie t, y false si no.
    case (Seq(), Nodo(_, m, _)) => m
    case (Seq(), Hoja(_, m)) => m
    case (c +: cs, Nodo(_, _, hijos)) =>
      hijos.find(h => raiz(h) == c) match {
        case Some(h) => pertenece(cs, h)
        case None => false
      }
    case (_ +: _, Hoja(_, _)) => false
  }

  def adicionar(s: Seq[Char], t: Trie): Trie = (s, t) match {
    // Adiciona una secuencia de uno o mas caracteres a un trie
    case (Seq(), Nodo(c, _, hs)) => Nodo(c, true, hs)
    case (Seq(), Hoja(c, _)) => Hoja(c, true)

    case (c +: cs, Nodo(rc, m, hs)) =>
      val (antes, despues) = hs.span(h => raiz(h) != c)
      despues match {
        case Nil => Nodo(rc, m, antes ++ List(crearRama(cs, c)))
        case h :: resto => Nodo(rc, m, antes ++ List(adicionar(cs, h)) ++ resto)
      }
    case (c +: cs, Hoja(rc, m)) => Nodo(rc, m, List(crearRama(cs, c)))
  }

  private def crearRama(cs: Seq[Char], c: Char): Trie = cs match {
    case Seq() => Hoja(c, true)
    case x +: xs => Nodo(c, false, List(crearRama(xs, x)))
  }

  def arbolDeSufijos(ss: Seq[Seq[Char]]): Trie = {
    // dada una secuencia no vacia de secuencias devuelve el arbol de sufijos asociado a esas secuencias
    val sufijos = for {
      s <- ss
      i <- 0 until s.length
    } yield s.drop(i)
    sufijos.foldLeft[Trie](Nodo('-', false, List[Trie]()))((t, s) => adicionar(s,t))
  }
}