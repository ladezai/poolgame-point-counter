# Weird Pool Game Counter

It is a counter for a game I made up.

The goal of this game is to make the most balanced sequence between Solid and Stripe ball when playing a pool game. 

If more than 3 S (or s) are put in a hole, then you lose. 

## Internal representation and additional rules of the game

However, there are a few more rules. Indeed, the sequence is just a sequence of multiplication, namely to put a Solid
ball in the hole represents a multiplication by the matrix 
$$ S = \left(\begin{array}{ccc}0 & 1 & 0 \\ 0 & 0 & 1 \\  0 & 0 & 0  \end{array}\right)$$
whereas striped balls are $s = S^t$. 
When your sequence multiplication goes to $0$, you lose. In case both players survive, the player with the most
alternating sequence win.
