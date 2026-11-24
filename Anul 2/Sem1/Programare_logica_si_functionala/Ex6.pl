adaugaLista([],C,C).
adaugaLista([H|T],C,[H|R]):-
    adaugaLista(T,C,R).

inloc([],_,_,[]).
inloc([H|T],E,K,R):-
    E = H,
    inloc(T,E,K,R1),
    adaugaLista(K,R1,R).
inloc([H|T],E,K,[H|R]):-
    E \= H,
    inloc(T,E,K,R).


maxim([L],L).
maxim([H|T],H):-
    maxim(T,R),
    H>=R.
maxim([H|T],R):-
    maxim(T,R),
    H<R.


inlocMaxim(L,K,R):-
    maxim(L,R1),
    inloc(L,R1,K,R).


