import {Link} from "@mui/material";

export default function Home() {
    return (
        <>
            <h1>Hello</h1>
            <Link
                href="/oauth2/authorization/discord"
            >Log in with Discord</Link>
        </>
    )
}