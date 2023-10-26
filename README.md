# Coding Challenge - JSON Parser

## Task
- Code a JSON Parser according to [this](https://codingchallenges.fyi/challenges/challenge-json-parser/).

## To run
To see that it the JSON parser passes all test cases, run `sbt test`.

## Notes
- Removed test case `fail18.json`
  - This is because the failure reason is that the list is too nested but JSON does not define the maximum nesting depth
