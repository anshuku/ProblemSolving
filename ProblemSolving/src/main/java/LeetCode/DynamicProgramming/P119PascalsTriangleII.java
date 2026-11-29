package LeetCode.DynamicProgramming;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/*
 * P119. Pascal's Triangle II - Easy
 * 
 * Given an integer rowIndex, return the rowIndex^th (0-indexed) row of the Pascal's triangle.
 * 
 * In Pascal's triangle, each number is the sum of the two numbers directly above it as shown:
 * 1 in all the sides, middle number is sum of above 2 numbers at [i - 1][j] and [i-1][j-1].
 * 
 * Approach - DP: Memoization, Tabulation, Math: Combinatorics
 */
public class P119PascalsTriangleII {

	public static void main(String[] args) {
//		int rowIndex = 0;
//		int rowIndex = 3;
		int rowIndex = 30;

		List<Integer> rowListMathArray = getRowMathArray(rowIndex);
		System.out.println("Math Array: The rowIndex th row of the Pascal's triangle is: " + rowListMathArray);

		List<Integer> rowListMathList = getRowMathList(rowIndex);
		System.out.println("Math List: The rowIndex th row of the Pascal's triangle is: " + rowListMathList);

		List<Integer> rowListMemoryOpt = getRowMemoryOpt(rowIndex);
		System.out.println("Memory Optimized: The rowIndex th row of the Pascal's triangle is: " + rowListMemoryOpt);

		List<Integer> rowListMemoized = getRowMemoized(rowIndex);
		System.out.println("Memoized: The rowIndex th row of the Pascal's triangle is: " + rowListMemoized);

		List<Integer> rowListCurrRowArray = getRowCurrRowArray(rowIndex);
		System.out
				.println("Current Row Array: The rowIndex th row of the Pascal's triangle is: " + rowListCurrRowArray);

		List<Integer> rowListCurrRowArrayAlt = getRowCurrRowArrayAlt(rowIndex);
		System.out.println(
				"Current Row Array Alt: The rowIndex th row of the Pascal's triangle is: " + rowListCurrRowArrayAlt);

		List<Integer> rowListCurrRowList = getRowCurrRowList(rowIndex);
		System.out.println("Current Row List: The rowIndex th row of the Pascal's triangle is: " + rowListCurrRowList);

		List<Integer> rowListCurrRowListAlt = getRowCurrRowListAlt(rowIndex);
		System.out.println(
				"Current Row List Alt: The rowIndex th row of the Pascal's triangle is: " + rowListCurrRowListAlt);

		List<Integer> rowListPascalTriangle = getRowPascalTriangle(rowIndex);
		System.out
				.println("Pascal Triangle: The rowIndex th row of the Pascal's triangle is: " + rowListPascalTriangle);
	}

	// Math: Combinatorics
	// Pascal's triangle definition: triangular array of the binomial coefficients.
	// The entry in the nth row and rth column of Pascal's triangle is nCr.
	// nCr = n!/r!*(n-r)! Binomial coefficients have an additive property, known as
	// Pascal's rule: nCr = (n-1)C(r-1) + (n-1)Cr ∀ r, n ∈ N^0, 0 <= r <= n.
	// If one notices clearly, the terms (n-1)C(r-1) & (n-1)Cr are the 2 numbers
	// directly above the number nCr in Pascal's triangle. This same recurrence was
	// used to solve this in the simplest approach.
	// Algorithm:
	// Now, knowledge of Pascal's rule doesn't gives any benefits over previous
	// approaches, but knowing that the Pascal's triangle are just binomial
	// coefficients will come in handy.
	// Successive binomical coefficient nC(r-1) and nCr differ by a factor of:
	// nCr / nC(r-1) = n!/r!*(n-r)! / n!/(r-1)!*(n-r+1)! = n-r+1/r
	// Thus, we can derive the next term in a row in Pascal's triangle, from a
	// preceding term. Running a single loop will give the required row.
	// * We know that each row starts with a 1, so we've a starting point.
	// * We also know that the kth row has exactly k+1 terms, so we know how long we
	// need to run the loop.
	// Time complexity - O(k), each term is calculated once, in constant time.
	// Space complexity - O(k), no extra space required other than that required to
	// hold the output.
	private static List<Integer> getRowMathArray(int rowIndex) {
		int n = rowIndex;
		int[] arr = new int[n + 1];
		arr[0] = 1;

//		for (int i = 1; i <= n; i++) {
//			arr[i] = (int) ((1l * arr[i - 1] * (n - i + 1)) / i);
//		}

		arr[n] = 1;
		for (int i = 1; i <= n / 2; i++) {
			arr[i] = (int) ((1l * arr[i - 1] * (n - i + 1)) / i);
			arr[n - i] = arr[i];
		}

		return Arrays.stream(arr).boxed().toList();
	}

	private static List<Integer> getRowMathList(int rowIndex) {
		List<Integer> list = new ArrayList<>();
		list.add(1);
		int n = rowIndex;

		for (int i = 1; i <= n; i++) {
			list.add((int) ((1L * list.getLast() * (n - i + 1)) / i));
		}

		return list;
	}

	// DP: memory efficient
	// In previous approach, we've maintained the previous row in memory on the
	// premise that we need terms from it to build the current row. This is
	// partially true, as we actually need just 2 terms above a term (present in the
	// previous row) to generate a term in the current row. So, in memory,
	// pascal[i][j] = pascal[i-1][j-1] + pascal[i-1][j] where pascal[i][j] is the
	// number in the ith row and jth column of Pascal's triangle. So, trying to
	// compute pascal[i][j], only the memory regions of pascal[i-1][j] and
	// pascal[i-1][j-1] are required to be accessed.
	// Algo:
	// We analyze when pascal[i][j] might be accessed. Given we've already employed
	// DP to save us valuable run-time, the access pattern for pascal[i][j] is:
	// WRITE pascal[i][j], generating it from pascal[i-1][j-1] and pascal[i-1][j]
	// READ pascal[i][j] to generate pascal[i+1][j]
	// READ pascal[i][j] to generate pascal[i+1][j+1]
	// Hence, once we've written pascal[i][j], 1) we don't ever need to modify it.
	// 2) It's only read a fixed number of times, i.e. twice (due to DP).
	// Assuming, if we kept the current row (in the process of being generated) and
	// the previous row, in the same memory block, we check what kind of access
	// patterns would be seen (assume pascal[j] means the jth number in a row).
	// * pascal[j] was somehow generated in a previous instance. It holds the
	// previous row value.
	// * pascal[j] (holds the jth number of the previous row) must be read when
	// writing out pascal[j] (the jth number of the current row).
	// * > They're in the same memory location, so there is conflict: the previous
	// row value of pascal[j] will be lost after the write-out.
	// * > Is it ok? If we don't need to read the previous row value of pascal[j]
	// anymore, is there any harm in writing out the current row value in its place?
	// * pascal[j] (which holds the jth number of the previous row) must be read
	// when writing out pascal[j + 1] (the j+1 th number of the current row). These
	// are 2 different memory locations, so there is no conflict.
	// If we manage to keep all read accesses on the previous row value of
	// pascal[j], before any write access to pascal[j] for the current row value, we
	// should be good! This is possible by evaluating each row from the end, instead
	// of the beginning. Thus, a new row value of pascal[j+1] must be generated
	// before doing so for pascal[j].
	// Time complextiy - O(n^2), although there is no savings in theoretical
	// computational complexity, in practice there are some minor wins:
	// * We've 1 array/list instead of two. So memory consumption is roughly half.
	// * No time wasted in swapping references to arrays/lists for previous and
	// current row.
	// * Locality of reference shines through here. Since every read is for
	// consecutive memory locations in the array/list, we get a performance boost.
	// Space complexity - O(k), no extra space is used other to hold the output.
	private static List<Integer> getRowMemoryOpt(int rowIndex) {
		int[] row = new int[rowIndex + 1];
		Arrays.fill(row, 1);

		for (int i = 1; i < rowIndex; i++) {
			for (int j = i; j > 0; j--) {
				row[j] += row[j - 1];
			}
		}
		return Arrays.stream(row).boxed().toList();
	}

	// Memoization
	// We use Pascal's triangle property where each number is the sum of the 2
	// numbers directly above it.
	// We use a function getNum(rowIndex, colIndex), which gives us the colIndex
	// (th) number in the rowIndex (th) row, we could simply build the kth row by
	// repeatedly calling getNum(...) for columns 0 to k while keeping col =
	// rowIndex as fixed. We can formulate our intuition into the following
	// recursion: getNum(rowIndex, colIndex) = getNum(rowIndex - 1, colIndex - 1) +
	// getNum(rowIndex - 1, colIndex).
	// The base case of recursion is:
	// 1. The 1st row is just a single 1, i.e. getNum(0, ...) = 1
	// 2. The 1st and last number of each row is 1, getNum(k, 0) = getNum(k, k) = 1.
	// There can be O(2^k) calls.
	// Time complexity reurrence without dp memo,
	// T(k,i) = T(k-1, i) + T(k-1, i-1) + O(1) ∋ T(k, k) = T(k, 0) = O(1)
	// T(k, m) takes kCm units of constant time.
	// For the kth row, total time required is:
	// T(k, 0) + T(k, 1) + ... + T(k, k - 1) + T(k,k) = ∑m = 0->k T(k, m)
	// ≃ ∑m = 0->k O (kCm) ≃ O (∑m = 0->k (kCm)) = O(2^k)
	// Space complexity - O(k), we need O(k) space to store the output of the kth
	// row. At worst, the recursive call stack has a maximum of k calls in memory,
	// each call taking constant space. That's O(k) worst case recursive call stack
	// space.
	// To calculate the higher row index records, we call the earlier getNum(...)
	// more than once (with a factor). It's better to store the results of
	// intermediate recursive calls for later use.
	// Simple memoization caches the results of deep recursive calls and provides
	// time savings on runtime.
	// Time complexity - O(n^2), the simple memoization makes sure that a particular
	// element is calculated only once. Assuming that our memoization cache allows
	// constant time lookup + update (like a hashmap), it takes constant time to
	// calculate each element in Pascal's triangle. Since calculating a row requires
	// calculating all the previous rows as well, we end up calculating 1 + 2 + 3 +
	// ... + (k+1) = (k+1)*(k+2)/2 ≃ k^2 elements for the kth row.
	// Space complexity - O(n^2), simple memoization would need to hold all 1 + 2 +
	// 3 + ... + k+1 = (k+1)*(k+2)/2 elements in the worst case. This would require
	// O(k^2) space.
	private static List<Integer> getRowMemoized(int rowIndex) {
		int[][] dp = new int[rowIndex + 1][rowIndex + 1];
		List<Integer> row = new ArrayList<>();

		for (int i = 0; i <= rowIndex; i++) {
			row.add(recursive(rowIndex, i, dp));
		}

		return row;
	}

	private static Integer recursive(int row, int col, int[][] dp) {
		if (row == col || row == 0 || col == 0) {
			return 1;
		}
		if (dp[row][col] > 0) {
			return dp[row][col];
		}
		return dp[row][col] = recursive(row - 1, col, dp) + recursive(row - 1, col - 1, dp);
	}

	private static List<Integer> getRowCurrRowArray(int rowIndex) {
		int[] curr = new int[1];
		int[] prev = new int[1];

		for (int i = 0; i <= rowIndex; i++) {
			curr = new int[i + 1];
			for (int j = 0; j <= i; j++) {
				if (j == 0 || j == i) {
					curr[j] = 1;
				} else {
					curr[j] = prev[j] + prev[j - 1];
				}
			}
			prev = curr;
		}
		return Arrays.stream(prev).boxed().toList();
	}

	private static List<Integer> getRowCurrRowArrayAlt(int rowIndex) {
		int[] prev = new int[0];

		for (int i = 0; i <= rowIndex; i++) {
			int[] curr = new int[i + 1];
			for (int j = 0; j <= i; j++) {
				curr[j] = 1;
			}

			for (int j = 1; j < i; j++) {
				curr[j] = prev[j - 1] + prev[j];
			}

			prev = curr;
		}
		return Arrays.stream(prev).boxed().toList();
	}

	// Generating a number for a particular row requires only 2 numbers from the
	// previous row. Consequently, generating a row only requires numbers from the
	// previous row. We can reduce the memory footprint by only keeping the latest
	// row generated, and use that to generate a new row.
	// Time complexity - O(k^2), we need to calculate O(k^2) elements for kth row.
	// Space complexity - O(k), we save space by keeping only the latest generated
	// row (prev) and hence only need O(k) extra space, other than the O(k) space
	// required to store the output.
	private static List<Integer> getRowCurrRowList(int rowIndex) {
		List<Integer> curr = new ArrayList<>();
		List<Integer> prev = new ArrayList<>();

		for (int i = 0; i <= rowIndex; i++) {
			curr = new ArrayList<>(Collections.nCopies(i + 1, 1));

//			curr = new ArrayList<>();
//			for (int j = 0; j <= i; j++) {
//				curr.add(1);
//			}

			for (int j = 1; j < i; j++) {
				curr.set(j, prev.get(j) + prev.get(j - 1));
			}

			prev = curr;
		}
		return prev;
	}

	private static List<Integer> getRowCurrRowListAlt(int rowIndex) {
		List<Integer> curr = new ArrayList<>();
		List<Integer> prev = new ArrayList<>();

		for (int i = 0; i <= rowIndex; i++) {
			curr = new ArrayList<>();
			for (int j = 0; j <= i; j++) {
				if (j == 0 || j == i) {
					curr.add(1);
				} else {
					curr.add(prev.get(j) + prev.get(j - 1));
				}
			}
			prev = curr;
		}
		return prev;
	}

	//
	public static List<Integer> getRowPascalTriangle(int rowIndex) {
		List<List<Integer>> list = new ArrayList<>();
		List<Integer> row = new ArrayList<>();

		for (int i = 0; i <= rowIndex; i++) {
			row = new ArrayList<>();
			for (int j = 0; j <= i; j++) {
				if (j == 0 || j == i) {
					row.add(1);
				} else {
					row.add(list.get(i - 1).get(j) + list.get(i - 1).get(j - 1));
				}
			}
			list.add(row);
		}

		return list.get(rowIndex);
	}
}
