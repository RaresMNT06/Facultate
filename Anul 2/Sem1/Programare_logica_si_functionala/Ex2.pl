invers([],C,C).
invers([H|T],C,R):-
    invers(T,[H|C],R).

adunaInv([],T,[]):-
    T=:=0.
adunaInv([],T,[T]):-
    T>0.
adunaInv([H|L],T,[D|R]):-
    S is H+T,
    D is S mod 10,
    T1 is S div 10,
    adunaInv(L,T1,R).

suma(L,C,R):-
    invers(L,[],L1),
    adunaInv(L1,C,R1),
    invers(R1,[],R).

inmulInv([],_,T,[]):-
    T=:=0.
inmulInv([],_,T,[T]):-
    T>0.
inmulInv([H|L],C,T,[D|R]):-
    I is H*C+T,
    D is I mod 10,
    T1 is I div 10,
    inmulInv(L,C,T1,R).

produs(L,C,R):-
    invers(L,[],L1),
    inmulInv(L1,C,0,R1),
    invers(R1,[],R).

