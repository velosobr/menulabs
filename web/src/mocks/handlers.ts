import { http, HttpResponse } from 'msw/http'
import account from '../../../api-contract/examples/account.json'

export const handlers = [http.get('/api/account', () => HttpResponse.json(account.value))]
