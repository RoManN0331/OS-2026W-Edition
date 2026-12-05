# Betriebssysteme WS 2026/27 · Übungsblatt 1

Solutions for exercise sheet 1, *Nebenläufigkeit mit POSIX Threads*
(task description: [OS-2026W-Uebungsblatt-1.pdf](OS-2026W-Uebungsblatt-1.pdf)).

All programs are written in C++20 and use only POSIX Threads
(`pthread_create`, `pthread_join`, `pthread_mutex_*`, `pthread_cond_*`) for concurrency.

## Project structure

| Folder    | Task                                         | Program     |
|-----------|----------------------------------------------|-------------|
| `a1/`     | Aufgabe 1 · Gemeinsamer Zähler               | `counter`   |
| `a2/`     | Aufgabe 2 · Beschränkter Puffer              | `buffer`    |
| `a3/`     | Aufgabe 3 · Kontotransfers                   | `transfers` |
| `a4/`     | Aufgabe 4 · Wiederverwendbare Barriere       | `barrier`   |
| `a5/`     | Aufgabe 5 · Spinlock und Spin Barrier        | `spin`      |
| `common/` | Helpers used by all tasks (`helpers.hpp`)    | –           |
| `data/`   | Measurement results (CSV)                    | –           |
| `eval.py` | Measurement script                           | –           |
| `out/`    | Compiled programs                            | –           |

## Requirements

- Linux (or another POSIX system)
- `g++` with C++20 support

## Build

Run these commands from the project root. The programs are written to `out/`.

```bash
mkdir -p out
g++ -std=c++20 -O0 -Wall -Wextra -pthread a1/counter.cpp   -o out/counter
g++ -std=c++20 -O2 -Wall -Wextra -pthread a2/buffer.cpp    -o out/buffer
g++ -std=c++20 -O2 -Wall -Wextra -pthread a3/transfers.cpp -o out/transfers
g++ -std=c++20 -O2 -Wall -Wextra -pthread a4/main.cpp a4/a_barrier_test.cpp a4/b_grid.cpp -o out/barrier
g++ -std=c++20 -O2 -Wall -Wextra -pthread a5/main.cpp a5/a_counter.cpp a5/b_grid.cpp -o out/spin
```

Aufgabe 1 is built with `-O0` on purpose (also by the measurement script): with `-O2`
the compiler can collapse the unprotected loop, so the data race in the `race` variant
often does not show up.

## Run

| Program     | Usage                                                         | Example                         |
|-------------|---------------------------------------------------------------|---------------------------------|
| `counter`   | `./out/counter <race\|mutex\|local> <threads> <n>`            | `./out/counter mutex 4 1000000` |
| `buffer`    | `./out/buffer <capacity> <producers> <consumers> <items_per_producer>` | `./out/buffer 1 4 2 10000` |
| `transfers` | `./out/transfers <accounts> <threads> <transfers_per_thread>` | `./out/transfers 10 4 1000000`  |
| `barrier`   | `./out/barrier test <threads> <rounds>`                       | `./out/barrier test 4 100000`   |
|             | `./out/barrier grid <threads> <size> <iterations>`            | `./out/barrier grid 4 1000 500` |
| `spin`      | `./out/spin counter <spin\|mutex> <threads> <n>`              | `./out/spin counter spin 4 1000000` |
|             | `./out/spin grid <spin\|block> <threads> <size> <iterations> <even\|uneven>` | `./out/spin grid spin 4 200 2000 even` |

Every program prints its result as `key=value` lines between `BEGIN RESULT` and `END RESULT`,
for example:

```
BEGIN RESULT
variant=mutex
threads=4
n=1000000
counter=4000000
expected=4000000
ok=1
time=0.312
cpu_time=1.124
END RESULT
```

Invalid arguments are rejected with a message and exit code 2.

## Measurements
Measurements are evaluated in a separate python script

```bash
python3 eval.py                        # all experiments, 5 runs each
python3 eval.py --runs 10 --only a1_counter,a5_grid
```

The script builds all programs into `out/` (`-O2`, Aufgabe 1 with `-O0`), runs every
parameter set several times (round-robin) and writes to `data/`:

| File                    | Content                                               |
|-------------------------|-------------------------------------------------------|
| `<group>_raw.csv`       | one row per run                                       |
| `<group>_summary.csv`   | per parameter set: all runs correct?, failed runs, time (median, min, max); depending on the task also median of CPU time, speedup or counter value |
| `environment.txt`       | CPU, OS, compiler, flags, number of runs              |

Groups: `a1_counter`, `a2_buffer`, `a3_transfers`, `a4_barrier_test`, `a4_grid`, `a5_counter`, `a5_grid`.

## Checking for data races

```bash
python3 eval.py --tsan
```

Builds all programs with ThreadSanitizer (`-fsanitize=thread -g`) into `out/tsan/`, runs every
variant once with small parameters and writes `data/tsan.csv` (race expected / reported).
Only the `race` variant of Aufgabe 1 is expected to report a data race.