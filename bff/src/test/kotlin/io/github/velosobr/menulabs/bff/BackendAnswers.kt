package io.github.velosobr.menulabs.bff

const val ORDER_ID = "5f0c2f0e-3d5b-4b7e-9a43-0d6f1f2a7c11"
const val CUSTOMER_NAME = "Cliente Exemplo"
const val CUSTOMER_PHONE = "+5511900000001"

fun backendOrder(
    id: String = ORDER_ID,
    number: Int = 1,
    customerName: String = CUSTOMER_NAME,
    customerPhone: String = CUSTOMER_PHONE,
) = """
    {
      "id": "$id", "version": 1, "number": $number, "status": "RECEIVED",
      "nextStatuses": ["ACCEPTED", "REJECTED"],
      "fulfillment": "PICKUP", "placedAt": "2026-12-30T12:00:00.123Z",
      "customer": {"name": "$customerName", "phone": "$customerPhone"},
      "items": [{"productName": "X-salada", "quantity": 2, "unitPrice": 2200, "total": 4400}],
      "currency": "BRL", "subtotal": 4400, "deliveryFee": 0, "total": 4400,
      "payment": {"method": "CASH", "status": "PENDING", "nextStatuses": ["CONFIRMED"], "changeFor": 5000, "refundDue": false}
    }
""".trimIndent().replace("\n", "")

fun backendChange(cursor: Int, order: String = backendOrder(number = cursor)) = """{"cursor":"$cursor","order":$order}"""
