adaugaLista([],C,C).
adaugaLista([H|T],C,[H|R]):-
    adaugaLista(T,C,R).


subst([],_,_,_,[]).
subst([H|T],E,K,P,R):-
    H=E,
    P=1,
    subst(T,E,K,0,R1),
    adaugaLista(K,R1,R).
subst([H|T],E,K,P,[H|R]):-
    H=E,
    P=0,
    subst(T,E,K,1,R).
subst([H|T],E,K,P,[H|R]):-
    H\=E,
    subst(T,E,K,P,R).

substPrincipal(T,E,K,R):-
    subst(T,E,K,1,R).
