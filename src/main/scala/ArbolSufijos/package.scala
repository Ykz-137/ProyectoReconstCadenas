package object ArbolSufijos {
  // Definiendo otra estructura para manipular Seq[Seq[Char]]
  abstract class Trie
  case class Nodo(car: Char, marcada: Boolean,hijos: List[Trie]) extends Trie
  case class Hoja(car: Char, marcada: Boolean) extends Trie

  def raiz(t: Trie): Char = {
    t match {
      case Nodo(c, _, _) => c
      case Hoja(c, _) => c
    }
  }

  def cabezas(t: Trie): Seq[Char] = {
    t match {
      case Nodo(_, _, lt) => lt.map(t => raiz(t))
      case Hoja(c, _) => Seq[Char](c)
    }
  }

  def hijosDe(t: Trie): List[Trie] = t match {
    case Nodo(_, _, hs) => hs
    case Hoja(_, _) => Nil
  }

  def estaMarcada(t: Trie): Boolean = t match {
    case Nodo(_, m, _) => m
    case Hoja(_, m) => m
  }

  def pertenece(s: Seq[Char], t: Trie): Boolean = {
    // Devuelve true si la secuencia s es reconocida por el trie t, y false si no.
    if (s.isEmpty) estaMarcada(t)
    else {
      hijosDe(t).filter(h => raiz(h) == s.head) match {
        case Nil => false
        case h :: _ => pertenece(s.tail, h)
      }
    }
  }

  def adicionar(s: Seq[Char], t: Trie): Trie = {
    // Adiciona una secuencia de uno o mas caracteres a un trie
    if (s.isEmpty) {
      t match {
        case Nodo(c, _, hs) => Nodo(c, true, hs)
        case Hoja(c, _) => Hoja(c, true)
      }
    } else {
      t match {
        case Hoja(c, m) =>
          Nodo(c, m, List(adicionar(s.tail, Hoja(s.head, false))))
        case Nodo(c, m, hs) =>
          if (hs.exists(h => raiz(h) == s.head))
            Nodo(c, m, hs.map(h => if (raiz(h) == s.head) adicionar(s.tail, h) else h))
          else
            Nodo(c, m, hs :+ adicionar(s.tail, Hoja(s.head, false)))
      }
    }
  }

  def arbolDeSufijos(ss: Seq[Seq[Char]]): Trie = {
    // dada una secuencia no vacia de secuencias devuelve el arbol de sufijos asociado a esas secuencias
    val vacio: Trie = Nodo(' ', false, Nil)
    val sufijos: Seq[Seq[Char]] =
      for {
        s <- ss
        i <- 0 until s.length
      } yield s.drop(i)
    sufijos.foldLeft(vacio)((t, suf) => adicionar(suf, t))
  }
}
