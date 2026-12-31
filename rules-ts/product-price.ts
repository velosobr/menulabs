export interface Product {
  id: string
  available: boolean
  price?: number | null
  variants?: ProductVariant[]
  groups: OptionGroup[]
}

export interface ProductVariant {
  id: string
  price: number
  available: boolean
  groupOverrides?: Record<string, GroupLimits>
}

export interface GroupLimits {
  min?: number
  max?: number
  includedQuantity?: number
}

export interface OptionGroup extends Required<GroupLimits> {
  id: string
  allowRepeat: boolean
  options: Option[]
}

export interface Option {
  id: string
  price: number
  available: boolean
}

export interface ProductSelection {
  variantId?: string
  options: SelectedOption[]
}

export interface SelectedOption {
  groupId: string
  optionId: string
  quantity: number
}

export interface RuleError {
  code: string
  path: string
  params?: Record<string, number>
}

export type ProductPrice = { unitPrice: number; groupCharges: Record<string, number> } | { errors: RuleError[] }

export function priceProduct(product: Product | undefined, selection: ProductSelection): ProductPrice {
  const unavailable = { errors: [{ code: 'PRODUCT_UNAVAILABLE', path: 'productId' }] }
  if (!product?.available) return unavailable

  const variant = product.variants?.find(({ id }) => id === selection.variantId)
  if (!selection.variantId && product.variants?.length) return { errors: [{ code: 'VARIANT_REQUIRED', path: 'variantId' }] }
  if (selection.variantId && !variant?.available) return { errors: [{ code: 'VARIANT_UNAVAILABLE', path: 'variantId' }] }

  const groups = groupsOf(product, variant?.id)
  if (!groups.every(canBeFilled)) return unavailable

  const errors = [...optionErrors(groups, selection.options), ...groupErrors(groups, selection.options)]
  if (errors.length > 0) return { errors }

  const groupCharges = Object.fromEntries(groups.map((group) => [group.id, chargeOf(group, selection.options)]))
  const basePrice = variant?.price ?? product.price ?? 0
  return { unitPrice: basePrice + sum(Object.values(groupCharges)), groupCharges }
}

/** The price of what is already chosen, also when a group still has too few or too many units. */
export function priceSoFar(product: Product, selection: ProductSelection): number | undefined {
  const variant = product.variants?.find(({ id }) => id === selection.variantId)
  const basePrice = product.variants?.length ? variant?.price : product.price
  if (basePrice == null) return undefined
  return basePrice + sum(groupsOf(product, variant?.id).map((group) => chargeOf(group, selection.options)))
}

/** The groups with the limits of a size. */
export function groupsOf(product: Product, variantId: string | undefined): OptionGroup[] {
  const variant = product.variants?.find(({ id }) => id === variantId)
  return product.groups.map((group) => ({ ...group, ...variant?.groupOverrides?.[group.id] }))
}

export const unitsOf = (entries: SelectedOption[]) => sum(entries.map(({ quantity }) => quantity))

function canBeFilled({ min, allowRepeat, options }: OptionGroup): boolean {
  const available = options.filter((option) => option.available).length
  return allowRepeat ? min === 0 || available > 0 : available >= min
}

function optionErrors(groups: OptionGroup[], selected: SelectedOption[]): RuleError[] {
  return selected.flatMap((first, index) => {
    const isSame = ({ groupId, optionId }: SelectedOption) => groupId === first.groupId && optionId === first.optionId
    if (selected.findIndex(isSame) < index) return []

    const entries = selected.filter(isSame)
    const path = `options.${first.groupId}.${first.optionId}`
    const group = groups.find(({ id }) => id === first.groupId)
    const option = group?.options.find(({ id }) => id === first.optionId)
    if (!group || !option?.available) return [{ code: 'OPTION_UNAVAILABLE', path }]
    const invalid = entries.find(({ quantity }) => quantity < 1)
    if (invalid) return [{ code: 'INVALID_QUANTITY', path, params: { min: 1, actual: invalid.quantity } }]
    return unitsOf(entries) > 1 && !group.allowRepeat ? [{ code: 'OPTION_NOT_REPEATABLE', path }] : []
  })
}

function groupErrors(groups: OptionGroup[], selected: SelectedOption[]): RuleError[] {
  return groups.flatMap(({ id, min, max }): RuleError[] => {
    const actual = unitsOf(selected.filter(({ groupId, quantity }) => groupId === id && quantity > 0))
    const path = `options.${id}`
    if (actual < min) return [{ code: 'GROUP_BELOW_MIN', path, params: { min, actual } }]
    return actual > max ? [{ code: 'GROUP_ABOVE_MAX', path, params: { max, actual } }] : []
  })
}

function chargeOf({ id, options, includedQuantity }: OptionGroup, selected: SelectedOption[]): number {
  const prices = selected
    .filter(({ groupId }) => groupId === id)
    .flatMap(({ optionId, quantity }) => Array<number>(quantity).fill(options.find((option) => option.id === optionId)?.price ?? 0))
  return sum(prices.sort((a, b) => b - a).slice(includedQuantity))
}

export const sum = (values: number[]) => values.reduce((total, value) => total + value, 0)
