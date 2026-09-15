from eGPS4Py.ete3egps.egps2.jvm_launcher import _load_jpype, start_jvm

FINAL_JAVA_CLASS = "api.rpython.EvolTreeManipulator"

def get_node_names(tree_path, target_htu=None, get_otu=False, get_htu=False):
    start_jvm()
    jpype = _load_jpype()
    java_class = jpype.JClass(FINAL_JAVA_CLASS)
    bridge = java_class()
    names = bridge.extractNodeNames(
        jpype.JString(str(tree_path)),
        None if target_htu is None else jpype.JString(str(target_htu)),
        jpype.JBoolean(bool(get_otu)),
        jpype.JBoolean(bool(get_htu)),
    )
    return [str(name) for name in names]
