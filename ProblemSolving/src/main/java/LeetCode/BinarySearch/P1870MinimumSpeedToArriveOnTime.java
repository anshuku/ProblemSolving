package LeetCode.BinarySearch;

/*
 * P1870. Minimum Speed to Arrive on Time - Medium
 * 
 * You are given a floating-point number hour, representing the amount of time you have to reach the office. 
 * To commute to the office, you must take n trains in sequential order. You are also given an integer 
 * array dist of length n, where dist[i] describes the distance (in kilometers) of the ith train ride.
 * 
 * Each train can only depart at an integer hour, so you may need to wait in between each train ride.
 * > For example, if the 1st train ride takes 1.5 hours, you must wait for an additional 
 * 0.5 hours before you can depart on the 2nd train ride at the 2 hour mark.
 * 
 * Return the minimum positive integer speed (in kilometers per hour) that all the trains must 
 * travel at for you to reach the office on time, or -1 if it is impossible to be on time.
 * 
 * Tests are generated such that the answer will not exceed 10^7 
 * and hour will have at most two digits after the decimal point.
 * 
 * Constraints:
 * > n == dist.length
 * > 1 <= n <= 10^5
 * > 1 <= dist[i] <= 10^5
 * > 1 <= hour <= 10^9
 * > There will be at most two digits after the decimal point in hour.
 * 
 * Approach - Binary Search
 */
public class P1870MinimumSpeedToArriveOnTime {

	public static void main(String[] args) {
//		int[] dist = { 1, 3, 2 };
//		double hour = 6;

//		int[] dist = { 1, 3, 2 };
//		double hour = 2.7;

//		int[] dist = { 1, 3, 2 };
//		double hour = 1.9;

		int[] dist = { 1, 1, 100000 };
		double hour = 2.01;

		int minSpeed = minSpeedOnTime(dist, hour);
		System.out.println("The min speed for all trains for reaching office on time: " + minSpeed);
	}

	// Binary Search
	// Each train will depart at an integer hour, so if we completed our 1st ride
	// at, say 2.4 hours, then we can only start riding the next train (if present)
	// at 3rd hour. As per description, the answer speed will not exceed 10^7. The
	// brute force approach is to do an exhaustive search over all the possible
	// speeds we have. We can iterate from 1 to 10^7, and find the first number that
	// can help us to complete the journey within the given time. We find the time
	// taken by trains for given speed by finding time required for individual rides
	// for each train, and then summing them up gives total time required. If this
	// total time is < than given hour then it could be possible answer. This isn't
	// efficient as we need to iterate over the whole search space and then iterate
	// over every train to find the total time.
	// We reduce the search space. Let's say the time required with speed s is t;
	// then it can be easily proved that the time required with speed > s will
	// always be less than or equal to t (in this case where there maybe a waiting
	// time for integer start hour for each train). In other words, a higher speed
	// will always required less or equal time. This means if for a speed s, the
	// time required is less than the time = given hour, then we don't need to look
	// for the speeds > s as we need the smallest speed possible, in this case, the
	// search space will reduce down to left side of s, i.e. speeds less than s.
	// If we increase the speeds, the time required will be in descending order.
	// Hence we can apply binary search. The time for every ride except the last one
	// is rounded off to nearest next integer as we can start the next ride only on
	// integer hour. The last ride however can be ended at decimal hour.
	// We will check for the speed in the middle of the search space, and if that is
	// within hour time, the search is reduced to the left half of the current
	// space, and if the time is more than hour, then the search space will change
	// to the right half of the current space. This way, we will always be able to
	// reduce our search space by half at every iteration. While finding the time
	// required with speed = mid. We add all the individual time for each train
	// ride. Note that for all the rides except the last one, we round off the
	// decimal to the next integer as we can start the next train only at an integer
	// hour. The last ride, however, can end at a decimal.
	// Time complexity - O(nlogk), after each iteration, the search space gets
	// reduced to half; hence the while loop will take logK operations. For each
	// such operation, we call the getTimeGivenSpeed function, which takes O(n)
	// time.
	// Space complexity - O(1)
	public static int minSpeedOnTime(int[] dist, double hour) {
		int n = dist.length;
		if (hour <= n - 1) {
			return -1;
		}

//		int start = 1;
		// As per question, we can't keep end as sum of the distance for edge cases
		// like: [1,1,100000]
//		int end = 10_000_000;

		// Optimization for start and end time
		int sum = 0;
		int max = 0;
		for (int distance : dist) {
			sum += distance;
			max = Math.max(max, distance);
		}

		double startD = 1.0 * sum / hour; // use (double) or 1.0 *
		int start = (int) startD;
		double endD = Math.max(max, 1.0 * dist[n - 1] / (hour - (n - 1)));
		int end = (int) endD;

		while (start <= end) {
			int mid = start + ((end - start) >> 1);

			if (getTimeGivenSpeed(dist, mid) > hour) {
				start = mid + 1;
			} else {
				end = mid - 1;
			}
		}
		return start;
	}

	private static double getTimeGivenSpeed(int[] dist, int speed) {
		int n = dist.length;

		double time = 0;

		// Round off to the next integer, as they're not the last ride.
		for (int i = 0; i < n - 1; i++) {
			double curr = (double) dist[i] / (double) speed; // (double) speed isn't mandatory
			time += Math.ceil(curr);
		}

		double curr = (double) dist[n - 1] / speed;
		time += curr;
		return time;
	}

}
