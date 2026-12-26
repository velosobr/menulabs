import { defineConfig } from '@hey-api/openapi-ts'

export default defineConfig({
  input: '../api-contract/openapi.yaml',
  output: 'src/core/api/generated',
  logs: { file: false },
  plugins: [
    '@hey-api/typescript',
    {
      name: 'zod',
      '~resolvers': {
        // The contract may gain enum values at any time (ADR 6).
        enum: (ctx) => {
          const unknown = ctx.$.literal('UNKNOWN')
          return ctx.$(ctx.plugin.imports.z)
            .attr('enum')
            .call(ctx.$.array(...ctx.nodes.items(ctx).enumMembers, unknown))
            .attr('catch')
            .call(unknown)
        },
        string: (ctx) => (ctx.schema.const === undefined ? ctx.nodes.base(ctx) : undefined),
      },
    },
  ],
})
