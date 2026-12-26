import { config } from 'zod'

// Zod compiles schemas with eval, which the security policy blocks.
config({ jitless: true })
