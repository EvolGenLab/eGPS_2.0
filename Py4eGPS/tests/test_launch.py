import time

from eGPS4Py import configure_runtime
from eGPS4Py.ete3egps.egps2.jvm_launcher import _load_jpype, start_jvm

FINAL_JAVA_CLASS = "api.rpython.TestJFrame"


def launch_me(string: str):
    start_jvm()
    jpype = _load_jpype()
    jd_class = jpype.JClass(FINAL_JAVA_CLASS)
    jd = jd_class()
    jd.showDemoWindow(string)


def test_get_picture(width: int, height: int):
    start_jvm()
    jpype = _load_jpype()
    jd_class = jpype.JClass(FINAL_JAVA_CLASS)
    return jd_class.renderDemoImageAsPng(width, height)


if __name__ == "__main__":
    configure_runtime(
        repo_root="C:/Users/yudal/Documents/project/eGPS2/eGPS_v2.1_windows_x64_selfTest/dependency-egps",
    )
    launch_me("Hello world")
    time.sleep(10)
