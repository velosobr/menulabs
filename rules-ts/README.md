# Rules in TypeScript

The rules of `shared/` that the storefront and the web dashboard preview in the browser. The server always decides.

Both languages run the tables of [`domain-examples/`](../domain-examples/README.md), so a rule only changes together with its examples. The code is imported as source: there is nothing to install or publish.

```sh
node --test rules-ts/*.test.mjs
```

`npm run check`, in `storefront/`, also checks the types and the style of this code.
