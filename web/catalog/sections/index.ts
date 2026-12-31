import type { Section } from '../section'
import { buttons } from './buttons'
import { choices } from './choices'
import { content } from './content'
import { confirm, sheet } from './dialogs'
import { notices, quick, situations } from './feedback'
import { fields } from './fields'
import { form } from './form'
import { entrance, queue, settings } from './pages'
import { tags } from './tags'

export const sections: Section[] = [buttons, tags, fields, form, choices, content, notices, quick, situations, confirm, sheet, queue, settings, entrance]
