# syntax=docker/dockerfile:1.7

ARG NODE_IMAGE=node:25-bookworm-slim
ARG PNPM_VERSION=10.32.1

FROM ${NODE_IMAGE} AS base
WORKDIR /app

ENV PNPM_HOME=/pnpm
ENV PATH=${PNPM_HOME}:${PATH}

ARG PNPM_VERSION
RUN npm install -g "pnpm@${PNPM_VERSION}"

FROM base AS deps
COPY . .

RUN test -f package.json || (echo "apps/frontend is not scaffolded yet. Add a SvelteKit package.json before building this image." >&2 && exit 1)
RUN --mount=type=cache,target=/pnpm/store pnpm install --frozen-lockfile

FROM deps AS dev
ENV HOST=0.0.0.0
ENV PORT=5173

EXPOSE 5173

CMD ["pnpm", "dev", "--host", "0.0.0.0", "--port", "5173"]

FROM deps AS build
RUN pnpm build

FROM ${NODE_IMAGE} AS runtime
WORKDIR /app

ENV NODE_ENV=production
ENV HOST=0.0.0.0
ENV PORT=3000

COPY --from=deps /app/package.json /app/package.json
COPY --from=deps /app/node_modules /app/node_modules
COPY --from=build /app/build /app/build

EXPOSE 3000

CMD ["node", "build"]
