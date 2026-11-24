nuAreDiv(N, D) :-
    D * D > N.
nuAreDiv(N, D) :-
    D * D =< N,
    N mod D =\= 0,
    D1 is D + 1,
    nuAreDiv(N, D1).

prim(N) :-
    N >= 2,
    nuAreDiv(N, 2).

sarPrime([], []).
sarPrime([H|T], R) :-
    prim(H),
    sarPrime(T, R).
sarPrime([H|T], [H|T]) :-
    \+ prim(H).

elimina([], []).
elimina([H], [H]).
elimina([H1, H2|T], R) :-
    prim(H1),
    prim(H2),
    sarPrime([H1, H2|T], L),
    elimina(L, R).
elimina([H1, H2|T], [H1|R]) :-
    \+ (prim(H1), prim(H2)),
    elimina([H2|T], R).
