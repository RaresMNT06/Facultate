cmmdc(A,0,A).
cmmdc(A,B,R):-
    B>0,
    C is  A mod B,
    cmmdc(B,C,R).


cmmmc(A,B,R):-
    cmmdc(A,B,D),
    R is A*B//D.

cmmmcLista([H],H).
cmmmcLista([H1,H2|T],R):-
    cmmmcLista([H2|T],R1),
    cmmmc(H1, R1, R).
