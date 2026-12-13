import scala.math.*
import scala.collection.mutable.Buffer
import scala.util.control.Breaks._

val precision = 15
val iterations = 600
val speed = 100.0

val L = 10
val w_alpha = 2
val w_beta = 3
val w_gamma = 2

val points = Buffer[Vector[Any]]()

// Main vectors

val v_x: Double => Double = t => L * (cos(w_alpha * t) * cos(w_beta * t))
val v_y: Double => Double = t => L * (sin(w_alpha * t) * cos(w_beta * t))
val v_z: Double => Double = t => -L * sin(w_beta * t)
val v = Vector(v_x, v_y, v_z)

val w_x: Double => Double = t => L * (cos(w_alpha * t) * sin(w_beta * t) * sin(w_gamma * t) - sin(w_alpha * t) * cos(w_gamma * t))
val w_y: Double => Double = t => L * (sin(w_alpha * t) * sin(w_beta * t) * sin(w_gamma * t) + cos(w_alpha * t) * cos(w_gamma * t))
val w_z: Double => Double = t => L * cos(w_beta * t) * sin(w_gamma * t)
val w = Vector(w_x, w_y, w_z)

val c_x: Double => Double = t => L * (cos(w_alpha * t) * sin(w_beta * t) * cos(w_gamma * t) + sin(w_alpha * t) * sin(w_gamma * t))
val c_y: Double => Double = t => L * (sin(w_alpha * t) * sin(w_beta * t) * cos(w_gamma * t) - cos(w_alpha * t) * sin(w_gamma * t))
val c_z: Double => Double = t => L * cos(w_beta * t) * cos(w_gamma * t)
val c = Vector(c_x, c_y, c_z)

// Opposite vectors

val negativeVx: Double => Double = t => -v_x(t)
val negativeVy: Double => Double = t => -v_y(t)
val negativeVz: Double => Double = t => -v_z(t)
val negativeV = Vector(negativeVx, negativeVy, negativeVz)

val negativeWx: Double => Double = t => -w_x(t)
val negativeWy: Double => Double = t => -w_y(t)
val negativeWz: Double => Double = t => -w_z(t)
val negativeW = Vector(negativeWx, negativeWy, negativeWz)

val negativeCx: Double => Double = t => -c_x(t)
val negativeCy: Double => Double = t => -c_y(t)
val negativeCz: Double => Double = t => -c_z(t)
val negativeC = Vector(negativeCx, negativeCy, negativeCz)


def generateFace(vector1Functions: Vector[Double => Double], vector2Functions: Vector[Double => Double], vector3Functions: Vector[Double => Double], iteration: Double, symbol: String) =

  val vector1 = vector1Functions.map(component => component(iteration))
  val vector2 = vector2Functions.map(component => component(iteration))
  val vector3 = vector3Functions.map(component => component(iteration))

  val precisionDecimal = precision.toDouble

  for k_1 <- (-precision).to(precision) do
    val k = k_1 / precisionDecimal
    for l_1 <- (-precision).to(precision) do
      val l = l_1 / precisionDecimal

      val vectorX = (vector1(0) + k * vector2(0) + l * vector3(0)).round.toInt
      val vectorY = (vector1(1) + k * vector2(1) + l * vector3(1)).round.toInt
      val vectorZ = (vector1(2) + k * vector2(2) + l * vector3(2)).round.toInt

      points.append(Vector[Any](vectorX, vectorY, vectorZ, symbol))


@main def main() =
  for x <- 1 to iterations do
    points.clear()

    generateFace(v, w, c, x / speed, "*")
    generateFace(w, v, c, x / speed, "-")
    generateFace(c, w, v, x / speed, "$")

    generateFace(negativeV, negativeW, negativeC, x / speed, "/")
    generateFace(negativeW, negativeV, negativeC, x / speed, ".")
    generateFace(negativeC, negativeW, negativeV, x / speed, "€")

    val scale = 4

    var outputGrid = Array.ofDim[String](scale * L, scale * L)

      for row <- 0.to(scale * L - 1) do
        val yCoordinate = (row - scale / 2.0 * L).round

        for column <- 0.to(scale * L - 1) do
          val xCoordinate = (column - scale / 2.0 * L).round
          var candidates = Buffer[Vector[Any]]()

            for point <- points do
              if point(0) == xCoordinate && point(1) == yCoordinate then
                candidates.append(Vector[Any](point(2), point(3)))

          if !candidates.isEmpty then
            var highestZ = candidates(0)(0)
            var symbolToPrint = candidates(0)(1)

            for candidate <- candidates do
              if candidate(0).asInstanceOf[Int] > highestZ.asInstanceOf[Int] then
                highestZ = candidate(0)
                symbolToPrint = candidate(1)

              outputGrid(row)(column) = symbolToPrint.asInstanceOf[String]

            else
              outputGrid(row)(column) = " "

    print("\u001b[2J\u001b[H")
    System.out.flush()

    outputGrid.foreach(row => println(row.toVector.mkString("")))
