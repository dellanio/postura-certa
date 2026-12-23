package br.com.posturacerta.analysis

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GeometryTest {
    @Test
    fun `articulacao esticada mede 180 graus`() {
        assertEquals(180.0, jointAngle(Point(0.0, 0.0), Point(0.0, 10.0), Point(0.0, 20.0))!!, TOLERANCE)
    }

    @Test
    fun `angulo reto mede 90 graus`() {
        assertEquals(90.0, jointAngle(Point(0.0, 0.0), Point(0.0, 10.0), Point(10.0, 10.0))!!, TOLERANCE)
    }

    @Test
    fun `articulacao fechada mede zero`() {
        assertEquals(0.0, jointAngle(Point(5.0, 0.0), Point(0.0, 0.0), Point(9.0, 0.0))!!, TOLERANCE)
    }

    @Test
    fun `lado para o qual o corpo aponta nao muda o angulo`() {
        val facingRight = jointAngle(Point(300.0, 400.0), Point(420.0, 610.0), Point(330.0, 820.0))!!
        val facingLeft = jointAngle(Point(-300.0, 400.0), Point(-420.0, 610.0), Point(-330.0, 820.0))!!
        assertEquals(facingRight, facingLeft, TOLERANCE)
    }

    @Test
    fun `pontos coincidentes nao tem angulo`() {
        assertNull(jointAngle(Point(1.0, 1.0), Point(1.0, 1.0), Point(2.0, 2.0)))
        assertNull(jointAngle(Point(2.0, 2.0), Point(1.0, 1.0), Point(1.0, 1.0)))
    }

    @Test
    fun `zero negativo conta como a mesma posicao`() {
        assertNull(jointAngle(Point(-0.0, 5.0), Point(0.0, 5.0), Point(3.0, 9.0)))
    }

    @Test
    fun `coordenada invalida nao tem angulo`() {
        val invalid = listOf(Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY)
        for (value in invalid) {
            assertNull(jointAngle(Point(value, 0.0), Point(0.0, 0.0), Point(1.0, 2.0)))
            assertNull(jointAngle(Point(1.0, 0.0), Point(0.0, value), Point(1.0, 2.0)))
            assertNull(jointAngle(Point(1.0, 0.0), Point(0.0, 0.0), Point(1.0, value)))
        }
    }

    private companion object {
        const val TOLERANCE = 1e-9
    }
}
