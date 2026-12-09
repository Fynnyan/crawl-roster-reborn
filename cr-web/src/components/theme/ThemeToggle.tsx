import {IconButton, useColorScheme} from "@mui/material";
import DarkModeIcon from '@mui/icons-material/DarkMode';
import LightModeIcon from '@mui/icons-material/LightMode';

export function ThemeToggle() {

    const {mode, setMode} = useColorScheme();
    const isDark = mode === "dark"

    return (
        <IconButton
            aria-label="Toggle dark mode"
            aria-pressed={isDark}
            onClick={() => setMode(isDark ? "light" : "dark")}
            size="medium"
            title={isDark ? "Switch to light mode" : "Switch to dark mode"}
        >
            {isDark ? <LightModeIcon/> : <DarkModeIcon/>}
        </IconButton >
    )
}