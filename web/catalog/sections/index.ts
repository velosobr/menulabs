import type { Section } from '../section'
import { buttons } from './buttons'
import { choices } from './choices'
import { content } from './content'
import { fields } from './fields'
import { form } from './form'
import { tags } from './tags'

export const sections: Section[] = [buttons, tags, fields, form, choices, content]
