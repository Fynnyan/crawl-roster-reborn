import type {ReactNode} from "react"
import {
    isRouteErrorResponse,
    Links,
    Meta,
    Outlet,
    Scripts,
    ScrollRestoration,
    useLoaderData,
    useRouteError,
} from "react-router"
import type {Route} from "./+types/root"
import {Container, CssBaseline, ThemeProvider} from "@mui/material";
import {themeConfig} from "@/components/theme/config.tsx";
import {Navbar} from "@/components/Navbar.tsx";

export async function clientLoader({request}: Route.ClientLoaderArgs) {
    return {authenticated: true}
}

clientLoader.hydrate = true as const

export function Layout({children}: { children: ReactNode }) {

    return (
        <html lang="en">
        <head>
            <meta charSet="utf-8"/>
            <meta name="viewport" content="width=device-width, initial-scale=1"/>
            <Meta/>
            <Links/>
            <title>Crawl Roster</title>
        </head>
        <body>
        <ThemeProvider theme={themeConfig}>
            <CssBaseline/>
            {children}
        </ThemeProvider>
        <ScrollRestoration/>
        <Scripts/>
        </body>
        </html>
    )
}


export default function App() {
    const {authenticated} = useLoaderData<typeof clientLoader>()

    return (
        <Container maxWidth="md">
            <Navbar isAuthenticated={authenticated}/>
            <Outlet/>
        </Container>
    )
}

export function HydrateFallback() {
    return (
        <Container>
            Loading Crawl Roster…
        </Container>
    )
}

export function ErrorBoundary() {
    const error = useRouteError()
    const message = isRouteErrorResponse(error)
        ? typeof error.data === "string"
            ? error.data
            : error.statusText
        : error instanceof Error
            ? error.message
            : "An unexpected error occurred."
    return (
        <main>
            {message}
        </main>
    )
}