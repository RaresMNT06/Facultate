sterg([],_,_,[]).
sterg([_|T],P,U,R):-
    P = U,
    P1 is P+1,
    UR is U*2+1,
    sterg(T,P1,UR,R).
sterg([H|T],P,U,[H,H|R]):-
    P\=U,
    0 is H mod 2,
    P1 is P+1,
    sterg(T,P1,U,R).
sterg([H|T],P,U,[H|R]):-
    P\=U,
    1 is H mod 2,
    P1 is P+1,
    sterg(T,P1,U,R).

stergPrincipal(L,R):-
    sterg(L,1,1,R).



