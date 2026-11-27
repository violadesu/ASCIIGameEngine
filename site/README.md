# site/

Published static pages for this project, mirrored here so changes are diffable.

| Path | Served at |
| --- | --- |
| `ASCII-GameEngine/docs/index.html` | https://npeteam.online/ASCII-GameEngine/docs/ |

## Local preview

The page links the site-wide stylesheet at `../../style.css`
(`https://npeteam.online/style.css`), which belongs to the host site and is not
part of this repository. Opening the file directly still shows the content but
without that stylesheet; for a pixel-accurate view, serve it through the site or
place a copy of `style.css` at `site/style.css` locally.

## Deploy

Upload the file and keep the target owned by the web server user:

```bash
plink -ssh -batch -hostkey <hostkey> -pw <password> ubuntu@<host> \
  "sudo tee /var/www/npeteam.online/ASCII-GameEngine/docs/index.html > /dev/null" \
  < site/ASCII-GameEngine/docs/index.html

plink -ssh -batch -hostkey <hostkey> -pw <password> ubuntu@<host> \
  "sudo chown www-data:www-data /var/www/npeteam.online/ASCII-GameEngine/docs/index.html"
```

Do not commit credentials or host keys to this repository.
