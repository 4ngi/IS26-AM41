# IS26-AM41
Progetto di Ingegneria del Software

TO DO:
- ANG: invitare responsabili
- ANG: l'input quit deve solamente lasciare la partita
- ANG: su partita terminata, resettare model lato client
- ANG: risolvere che un giocatore con 0 pick blocca il gioco
- LIV: disconnessione wifi rmi non funziona
- LIV: catchare i warning
- ANNA: fare logging lato server di tutte le azioni chiamate dal client (scrivere azione + token, nickname, gameid)
- ANNA + SERE: join game
- Scrivere lista di cose da testare domani
- giornata di test (disconnessioni, game logic, interfaces, gestione dei vari game nel server, runanre jar)

- finire i test (codice)
- il client che si disconnette dalla partita non deve ricevere la notifica di fine partita
- database
- documentazione: leggi le varie specifiche di documentazione
- UML alto livello
- UML serena aggiornato
- UML di dettaglio (generati da IntelliJ)
- sequence diagram del protocollo di comunicazione tra client e server
- documentazione java doc
- abbellimenti




ABBELLIMENTO:
- GUI
  - togliere i riquadrini delle singole offer tiles 
  - in pick card state non va bene che si alza 
  l’offertile quando passo sopra col mouse
  - la scritta rows refreshed è da migliorare
  - background1 e loginbackground sono diversi
  - far danzare gli eventi
  - aggiungere tribe deck alla gui (gestione era)
  - istruzioni carta su mouse hover 
  - player bianco su bianco
  - rivedere player tribes
  - scrivere di chi è il turno corrente
  
- CLI
  - levare rows refreshed
  - aggiungere un helper
  - endGamePP è sformattato
  - togliere i numeri dalle carte