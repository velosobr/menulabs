---
status: "accepted"
date: 2027-01-02
deciders: Lino Veloso
---

# Build the Pix code from the current key of the store

## Context and Problem Statement

The customer pays the store directly, with a Pix code that carries the key of the store and the amount (PAG-01). The platform never touches the money, so whoever changes the key decides where it goes (SEG-08). The key may be the CPF or the phone of a person. Where does the key live, who may change it, and which key does an unpaid order use?

## Decision Drivers

- An open session is not enough to divert the money of a store.
- A store that typed the wrong key can fix the orders that were not paid yet.
- As few copies of a CPF as possible.
- Automatic confirmation (PAG-04) comes later, without rewriting the orders.

## Considered Options

- Build the code when it is read, with the current key
- Save the key, or the whole code, with each order
- Let the server draw the QR code

## Decision Outcome

Chosen option: "Build the code when it is read, with the current key", because the key then exists in one place, and fixing it fixes every unpaid order.

**Key**

- **One place.** The accepted methods and the key are one more setting of the store, with its own version ([ADR 26](0026-give-each-setting-of-a-store-its-own-version.md)).
- **Password again.** Any change of the key, the receiver or the city needs a password typed in the last 5 minutes. Changing only the accepted methods does not.
- **Never guessed.** The type comes from the value. CPF and CNPJ have their digits checked, and a phone needs the `+` and the country. A doubtful value is refused.
- **Record.** Each change keeps the account, the instant, the type and a part of both keys. The application can only add records.
- **Who sees it.** The members of the store read the whole key. The customer only finds it inside the code of an order to pay.

**Code**

- **When.** Only while the payment is pending and the order was neither rejected nor cancelled.
- **Identifier.** `PEDIDO` and the number of the order, which the store finds in the bank statement.
- **Receiver.** Written without accents. A name that does not fit is refused, and never cut.
- **Drawing.** The clients draw the QR code from the text.
- **Provider.** Orders only know `PixCodes`, which answers the code that pays an order. A provider will be another implementation.

### Consequences

- Good, because a stolen session cannot change the key after the first minutes, and every change has a name.
- Good, because a new key works at once, also for the orders that are waiting.
- Good, because no order has a CPF that the store already replaced.
- Bad, because a customer who copied the code before the change still pays the old key.
- Bad, because an unpaid order has no code when the store removes its key.
- Bad, because the record cannot prove the whole old key.
- Bad, because nobody here knows if the key exists. Only the bank of the customer does, and it shows the owner before the payment.

### Confirmation

- A test builds the example of the manual of the Central Bank, and a reader that shares no code with the generator checks the others.
- Tests change the key without the password, over an old version and at the same time, and count the records.
- `StoreIsolationTest` attacks the record, and `PersonalDataLeakTest` looks for the key and the code.

## Pros and Cons of the Options

### Save the key, or the whole code, with each order

- Good, because an order always shows the same code.
- Bad, because a wrong key keeps receiving until the last open order.
- Bad, because each order would have a copy of what may be a CPF.

### Let the server draw the QR code

- Good, because the clients need no library.
- Bad, because it is one more public route with payment data, and one more image library in the server.
- Bad, because most customers buy on the phone, where they copy the code.

## More Information

- Requirements: PAG-01, PAG-02, PAG-04 and SEG-08 in `PRD.md`.
- Standards: [Pix initiation manual](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/II_ManualdePadroesparaIniciacaodoPix.pdf), version 2.11.0, and [DICT manual](https://www.bcb.gov.br/content/estabilidadefinanceira/pix/Regulamento_Pix/X_ManualOperacionaldoDICT.pdf), version 8.5.
- Related: [0006](0006-write-the-client-api-contract-first-and-only-add-to-it.md), [0008](0008-isolate-stores-with-row-level-security.md), [0012](0012-sign-in-with-short-access-tokens-and-rotating-refresh-tokens.md), [0026](0026-give-each-setting-of-a-store-its-own-version.md), [0030](0030-record-each-change-of-an-order-with-its-account.md).
- Revisit with PAG-04, or if customers often pay a key that was replaced.
