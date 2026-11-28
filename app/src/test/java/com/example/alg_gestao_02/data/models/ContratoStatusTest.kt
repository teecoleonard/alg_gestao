package com.example.alg_gestao_02.data.models

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ContratoStatusTest {

    private fun contrato(status: String?) = Contrato(
        clienteId = 1,
        contratoValor = 0.0,
        statusContrato = status
    )

    @Test
    fun `isEmAndamento reconhece status exato`() {
        assertTrue(contrato("EM_ANDAMENTO").isEmAndamento())
    }

    @Test
    fun `isEmAndamento reconhece variacoes de caixa e separador`() {
        assertTrue(contrato("em_andamento").isEmAndamento())
        assertTrue(contrato("Em Andamento").isEmAndamento())
        assertTrue(contrato(" EM-ANDAMENTO ").isEmAndamento())
    }

    @Test
    fun `isEmAndamento rejeita outros status`() {
        assertFalse(contrato("PENDENTE").isEmAndamento())
        assertFalse(contrato(null).isEmAndamento())
    }

    @Test
    fun `isFinalizado reconhece variacoes de caixa`() {
        assertTrue(contrato("FINALIZADO").isFinalizado())
        assertTrue(contrato("finalizado").isFinalizado())
        assertTrue(contrato(" Finalizado ").isFinalizado())
    }

    @Test
    fun `isFinalizado rejeita outros status`() {
        assertFalse(contrato("EM_ANDAMENTO").isFinalizado())
        assertFalse(contrato(null).isFinalizado())
    }

    // AC-1: o app reconhece o status PAGO (antes caia no fallback PENDENTE)

    @Test
    fun `fromString reconhece PAGO em vez de cair no fallback`() {
        val status = StatusContrato.fromString("PAGO")
        assertEquals("PAGO", status.valor)
        assertEquals("Pago", status.descricao)
        assertNotEquals(StatusContrato.PENDENTE, status)
    }

    @Test
    fun `PAGO tem badge proprio distinto de FATURADO`() {
        val pago = StatusContrato.fromString("PAGO")
        assertEquals("💵", pago.getIcone())
        assertEquals(0xFF2E7D32.toInt(), pago.getCor())
        assertNotEquals(StatusContrato.FATURADO.getIcone(), pago.getIcone())
        assertNotEquals(StatusContrato.FATURADO.getCor(), pago.getCor())
    }

    @Test
    fun `getStatusContratoEnum do contrato pago devolve PAGO`() {
        assertEquals("Pago", contrato("PAGO").getStatusContratoEnum().descricao)
    }

    // AC-2: isPago tolera as variacoes que o backend pode mandar

    @Test
    fun `isPago reconhece variacoes de caixa e espaco`() {
        assertTrue(contrato("PAGO").isPago())
        assertTrue(contrato("pago").isPago())
        assertTrue(contrato(" Pago ").isPago())
        assertTrue(contrato("PAGOS").isPago())
    }

    @Test
    fun `isPago rejeita outros status`() {
        assertFalse(contrato("PENDENTE").isPago())
        assertFalse(contrato("EM_ANDAMENTO").isPago())
        assertFalse(contrato(null).isPago())
    }

    // AC-3: isFaturado e isPago nao se confundem

    @Test
    fun `isFaturado e isPago nao se confundem`() {
        assertTrue(contrato("FATURADO").isFaturado())
        assertFalse(contrato("FATURADO").isPago())
        assertTrue(contrato("PAGO").isPago())
        assertFalse(contrato("PAGO").isFaturado())
    }

    @Test
    fun `isFaturadoOuPago cobre os dois status e so eles`() {
        assertTrue(contrato("FATURADO").isFaturadoOuPago())
        assertTrue(contrato("PAGO").isFaturadoOuPago())
        assertFalse(contrato("EM_ANDAMENTO").isFaturadoOuPago())
        assertFalse(contrato("FINALIZADO").isFaturadoOuPago())
        assertFalse(contrato(null).isFaturadoOuPago())
    }
}
