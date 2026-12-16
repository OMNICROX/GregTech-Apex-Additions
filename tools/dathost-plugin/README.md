# DatHost Minecraft

Lets Claude work with your DatHost Minecraft server: read the live console and logs, look into crashes and lag, send commands, start/stop the server, and read, edit, upload and download files.

Claude asks you first before anything that changes the server (commands that do something, restarts, file edits and uploads). Reading the console and logs needs no ask.

## Components

- **dathost** connector: talks to DatHost's API from your PC. Needs Python 3 (no extra packages).
- **dathost-server** skill: tells Claude how to use it safely and how to diagnose common server problems.

## Setup (once, about 5 minutes)

DatHost's API logs in with an email and password (it has no API keys). Use a separate DatHost login for Claude, so your own password is never stored anywhere:

1. **Make a second DatHost account** with another email address, and give it its own password.
2. **Invite it to your account:** in the DatHost control panel, open your account settings, find the access/sub-user section, and invite the second email. Accept the invite from that account.
3. **Create the login file on your PC:** make a folder named `.dathost` in your user folder (`C:\Users\<you>\.dathost`) and in it a file named `credentials.json` with:

   ```json
   {
     "email": "the-second-account@example.com",
     "password": "its password",
     "account_email": "your-main-dathost-email@example.com"
   }
   ```

   `account_email` tells DatHost to act on your main account. If you have more than one server, add `"server_id": "..."` (Claude can list the ids for you).
4. **Python:** if `python --version` doesn't work in a terminal, install Python 3 from python.org and tick "Add to PATH".
5. Restart the Claude desktop app, then ask Claude: "check my DatHost setup".

The login file stays on your PC. The connector never shows the password to Claude.

To remove access at any time, remove the second account's invite in DatHost.

## Usage

Just ask, for example:
- "Check the server console"
- "Why did the server crash?"
- "Is the server lagging?"
- "Whitelist Steve" (Claude asks before sending)
- "Restart the server" (Claude asks first and tells you how many players are on)
- "Upload this mod jar to the server's mods folder"
