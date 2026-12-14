# Chapter 1 findings (not fixed in this chapter)

## Finding 1: No authentication.
Anyone who can reach the API, can call it. Planned: Chapter 2.

## Finding 2: No object-level authorization (BOLA/IDOR). 
Any caller can transfer from my account ID. Planned: Chapter 3

## Finding 3: Race condition (lost update)
`race.sh` sends 20 parallel transfers of 100 from  Alice (balance 1000).
All 20 return HTTP 200, but Alice's balance drops only 200.
Acknowledged transfers were not applied. Not fixed. Planned: dedicated post.