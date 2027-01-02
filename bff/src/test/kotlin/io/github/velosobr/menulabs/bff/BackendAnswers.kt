package io.github.velosobr.menulabs.bff

const val ORDER_ID = "5f0c2f0e-3d5b-4b7e-9a43-0d6f1f2a7c11"
const val TRACKING_CODE = "V7k2mQ9xT4bN8wR1cY6zLA"
const val CUSTOMER_NAME = "Cliente Exemplo"
const val CUSTOMER_PHONE = "+5511900000001"

const val MEMBER_NAME = "Marina Teste"
const val WRITTEN_REASON = "Cliente Exemplo desistiu por telefone"

private val receivedEvent = event("2026-12-30T12:00:00.123Z", orderStatus = "RECEIVED")

private fun event(at: String, actorName: String? = null, orderStatus: String? = null, paymentStatus: String? = null): String {
    val (name, order, payment) = listOf(actorName, orderStatus, paymentStatus).map { value -> value?.let { "\"$it\"" } }
    return """{"at": "$at", "actorName": $name, "orderStatus": $order, "paymentStatus": $payment}"""
}

fun backendOrder(
    id: String = ORDER_ID,
    number: Int = 1,
    customerName: String = CUSTOMER_NAME,
    customerPhone: String = CUSTOMER_PHONE,
    status: String = "RECEIVED",
    nextStatuses: String = """["ACCEPTED", "REJECTED"]""",
    cancellation: String? = null,
    events: String = receivedEvent,
) = """
    {
      "id": "$id", "trackingCode": "$TRACKING_CODE", "version": 1, "number": $number, "source": "STOREFRONT", "status": "$status",
      "nextStatuses": $nextStatuses,
      "fulfillment": "PICKUP", "placedAt": "2026-12-30T12:00:00.123Z",
      "customer": {"name": "$customerName", "phone": "$customerPhone"}, "address": null,
      "items": [{"productName": "X-salada", "variantName": null, "quantity": 2, "unitPrice": 2200, "total": 4400, "note": null, "groups": []}],
      "currency": "BRL", "subtotal": 4400, "deliveryFee": 0, "total": 4400,
      "payment": {"method": "CASH", "status": "PENDING", "nextStatuses": ["CONFIRMED"], "changeFor": 5000, "refundDue": false},
      "cancellation": $cancellation, "events": [$events]
    }
""".trimIndent().replace("\n", "")

/** With a size, options, a note and the address, where a person may write anything. */
fun backendDelivery(typed: String = "Sem açúcar") = """
    {
      "id": "$ORDER_ID", "trackingCode": "$TRACKING_CODE", "version": 1, "number": 2, "source": "STOREFRONT", "status": "RECEIVED",
      "nextStatuses": ["ACCEPTED", "REJECTED"],
      "fulfillment": "DELIVERY", "placedAt": "2026-12-30T12:00:00.123Z",
      "customer": {"name": "$CUSTOMER_NAME", "phone": "$CUSTOMER_PHONE"},
      "address": {"street": "Rua das Acácias", "number": "s/n", "complement": null, "neighborhood": "Centro", "reference": "$typed"},
      "items": [{"productName": "Tapioca", "variantName": "Grande", "quantity": 2, "unitPrice": 2000, "total": 4000, "note": "$typed",
        "groups": [{"name": "Recheios", "includedQuantity": 1, "charge": 200,
          "options": [{"name": "Queijo coalho", "quantity": 1, "price": 300}, {"name": "Coco", "quantity": 1, "price": 200}]}]}],
      "currency": "BRL", "subtotal": 4000, "deliveryFee": 700, "total": 4700,
      "payment": {"method": "CARD", "status": "PENDING", "nextStatuses": ["CONFIRMED"], "changeFor": null, "refundDue": false},
      "cancellation": null, "events": [$receivedEvent]
    }
""".trimIndent().replace("\n", "")

/** Cancelled by someone whose account was deleted. */
fun backendCancelledOrder() = backendOrder(
    status = "CANCELLED",
    nextStatuses = "[]",
    cancellation = """{"reason": "OTHER", "text": "$WRITTEN_REASON"}""",
    events = listOf(
        receivedEvent,
        event("2026-12-30T12:01:00Z", MEMBER_NAME, orderStatus = "ACCEPTED"),
        event("2026-12-30T12:02:00Z", MEMBER_NAME, paymentStatus = "CONFIRMED"),
        event("2026-12-30T12:03:00Z", orderStatus = "CANCELLED"),
    ).joinToString(),
)

fun backendChange(cursor: Int, order: String = backendOrder(number = cursor)) = """{"cursor":"$cursor","order":$order}"""
