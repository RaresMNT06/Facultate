




per(_,[],[]).
per(E,[H|T],[[E,H]|R]):-
    E\=H,
    per(E,T,R).
per(E,[H|T],R):-
    E=H,
    per(E,T,R).

perechi([],[]).
perechi([H|T], R):-
    per(H,T,R).









