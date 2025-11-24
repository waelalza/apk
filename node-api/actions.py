ACTIONS = {
    "restart_docker": "systemctl restart docker",
    "restart_tailscale": "systemctl restart tailscaled",
    "restart_bot": "systemctl restart my-bot.service",
    "reboot_node": "reboot now",
    "update_system": "apt update && apt upgrade -y && apt autoremove -y",
    "restart_wireguard": "wg-quick down wg0 && wg-quick up wg0",
}

