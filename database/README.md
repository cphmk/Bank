# Database – Kagerupsømagle Andelskasse

MySQL 8 i Docker med seed data.

## Kør

```bash
docker-compose up -d
```

## Stop

```bash
docker-compose down
```

## Nulstil (slet data og kør init.sql igen)

```bash
docker-compose down -v
docker-compose up -d
```

## Forbindelse

| Parameter | Værdi |
|---|---|
| Host | localhost |
| Port | 3306 |
| Database | bankapp |
| Bruger | bankuser |
| Password | bankpass |

## Testbrugere

| Email | Password | Rolle | Har konto? |
|---|---|---|---|
| admin@ka.dk | admin123 | ADMIN | Nej (kun overblik) |
| hans@ka.dk | hans123 | USER | Ja – 24.580,50 kr |
| mette@ka.dk | mette123 | USER | Ja – 112.000 kr |
| lars@ka.dk | lars123 | USER | Ja – 3.200 kr |
| sofia@ka.dk | sofia123 | USER | Ja – 850 kr |

Alle passwords er BCrypt-hashede med unikt random salt (cost factor 10).
