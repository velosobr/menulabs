package io.github.velosobr.menulabs.accounts

import io.github.velosobr.menulabs.common.store.StoreBlockChanged
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener

@Component
class StoreNotices(private val storeMemberRepository: StoreMemberRepository, private val emailQueue: EmailQueue) {

    @TransactionalEventListener
    fun tellOwners(change: StoreBlockChanged) = emailQueue.runLater {
        storeMemberRepository.findOwnerEmails(change.storeId).forEach { recipient ->
            emailQueue.runLater { emailQueue.deliver(if (change.blocked) storeBlockedEmail(recipient) else storeUnblockedEmail(recipient)) }
        }
    }
}

private const val CONTACT =
    "Quer saber o motivo ou pedir a liberação? Fale com a equipe do MenuLabs pelo contato que você já usa. Nunca pedimos a sua senha."

private fun storeBlockedEmail(recipient: String) = noticeEmail(
    recipient,
    subject = "Uma loja da sua conta foi bloqueada no MenuLabs",
    heading = "Uma loja da sua conta foi bloqueada",
    paragraphs = listOf(
        "A equipe do MenuLabs bloqueou uma loja da sua conta. Enquanto isso, o site dela não abre, ela não recebe pedidos e o painel dela fica fechado.",
        "Nada foi apagado. Se a loja for liberada, pedidos, cardápio e link voltam como estavam.",
    ),
    footer = CONTACT,
)

private fun storeUnblockedEmail(recipient: String) = noticeEmail(
    recipient,
    subject = "Uma loja da sua conta voltou a funcionar no MenuLabs",
    heading = "Uma loja da sua conta voltou a funcionar",
    paragraphs = listOf("A equipe do MenuLabs liberou uma loja da sua conta. O site e o painel dela voltaram, com pedidos, cardápio e link como estavam."),
    footer = "Confira na fila os pedidos que estavam em andamento antes do bloqueio.",
)
