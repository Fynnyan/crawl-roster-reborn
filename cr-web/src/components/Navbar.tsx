import {AppBar, Box, Link, Stack, Toolbar, Typography} from "@mui/material";
import {ThemeToggle} from "@/components/theme/ThemeToggle.tsx";

export interface NavbarProps {
    isAuthenticated: Boolean
}

export const Navbar = ({isAuthenticated}: NavbarProps) => {
    return (
        <AppBar position="static">
            <Toolbar sx={{justifyContent: "space-between"}}>
                <Box>
                    <Typography>
                        Crawl Roster
                    </Typography>
                </Box>
                <Stack direction={"row"} useFlexGap={true} spacing={"0.5rem"} sx={{alignItems: "center"}}>
                    {isAuthenticated && <Link href="/oauth2/authorization/discord">Login</Link>}
                    <ThemeToggle/>
                </Stack>
            </Toolbar>
        </AppBar>
    )
}