package io.github.velosobr.menulabs.app.orders.presentation

import androidx.lifecycle.ViewModel
import io.github.velosobr.menulabs.app.orders.domain.SeenOrders

/** Belongs to the session, so that changing the store does not forget what was seen. */
class SeenOrdersViewModel : ViewModel() {
    val seenOrders = SeenOrders()
}
